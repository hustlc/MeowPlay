import AVFoundation
import Combine
import Foundation

/// Records a short clip of the cat through the microphone and extracts loudness features.
/// Audio is written to a temporary file on this device, analyzed locally, and never uploaded.
@MainActor
final class CatVoiceRecorder: NSObject, ObservableObject {
    enum Phase: Equatable {
        case idle
        case recording
        case analyzing
        case finished
        case denied
        case failed(String)
    }

    static let maxDuration: TimeInterval = 10
    static let sampleInterval: TimeInterval = 0.05
    private static let minimumDuration: TimeInterval = 0.5

    @Published private(set) var phase: Phase = .idle
    @Published private(set) var elapsed: TimeInterval = 0
    @Published private(set) var meterLevel: Float = 0
    @Published private(set) var features: CatVoiceFeatures?
    @Published private(set) var recordingURL: URL?
    @Published private(set) var isPlayingBack = false

    private var recorder: AVAudioRecorder?
    private var playbackPlayer: AVAudioPlayer?
    private var meterTask: Task<Void, Never>?
    private var samples: [Float] = []
    private var startedAt: Date?

    private static var recordingFileURL: URL {
        FileManager.default.temporaryDirectory.appendingPathComponent("meowplay-cat-note.m4a")
    }

    nonisolated override init() {
        super.init()
    }

    /// Asks for microphone access (first time only) and starts a recording.
    func start() async {
        guard phase != .recording, phase != .analyzing else { return }
        stopPlayback()

        let granted = await requestPermission()
        guard granted else {
            phase = .denied
            return
        }

        do {
            let session = AVAudioSession.sharedInstance()
            try session.setCategory(.playAndRecord, mode: .default, options: [.defaultToSpeaker])
            try session.setActive(true)

            removeRecordingFile()
            let url = Self.recordingFileURL
            let settings: [String: Any] = [
                AVFormatIDKey: Int(kAudioFormatMPEG4AAC),
                AVSampleRateKey: 44_100.0,
                AVNumberOfChannelsKey: 1,
                AVEncoderAudioQualityKey: AVAudioQuality.medium.rawValue
            ]
            let next = try AVAudioRecorder(url: url, settings: settings)
            next.delegate = self
            next.isMeteringEnabled = true
            guard next.prepareToRecord(), next.record() else {
                phase = .failed("The microphone could not start recording. Please try again.")
                return
            }

            recorder = next
            recordingURL = url
            samples = []
            features = nil
            elapsed = 0
            meterLevel = 0
            startedAt = Date()
            phase = .recording
            startMeterLoop()
        } catch {
            phase = .failed(error.localizedDescription)
        }
    }

    /// Stops an active recording and turns the captured levels into features.
    func stop() {
        guard phase == .recording else { return }
        finishRecording()
    }

    /// Stops everything and removes the temporary recording.
    func reset() {
        phase = .idle
        meterTask?.cancel()
        meterTask = nil
        if let recorder {
            self.recorder = nil
            recorder.stop()
        }
        stopPlayback()
        removeRecordingFile()
        samples = []
        features = nil
        elapsed = 0
        meterLevel = 0
        startedAt = nil
        try? AVAudioSession.sharedInstance().setActive(false, options: [.notifyOthersOnDeactivation])
    }

    func togglePlayback() {
        if isPlayingBack {
            stopPlayback()
            return
        }
        guard let url = recordingURL, FileManager.default.fileExists(atPath: url.path) else { return }
        do {
            let session = AVAudioSession.sharedInstance()
            try session.setCategory(.playback, mode: .default, options: [])
            try session.setActive(true)
            let player = try AVAudioPlayer(contentsOf: url)
            player.delegate = self
            guard player.play() else { return }
            playbackPlayer = player
            isPlayingBack = true
        } catch {
            isPlayingBack = false
        }
    }

    func stopPlayback() {
        guard playbackPlayer != nil || isPlayingBack else { return }
        playbackPlayer?.stop()
        playbackPlayer = nil
        isPlayingBack = false
        try? AVAudioSession.sharedInstance().setActive(false, options: [.notifyOthersOnDeactivation])
    }

    // MARK: - Private

    private func requestPermission() async -> Bool {
        switch AVAudioApplication.shared.recordPermission {
        case .granted:
            return true
        case .denied:
            return false
        case .undetermined:
            return await withCheckedContinuation { continuation in
                AVAudioApplication.requestRecordPermission { granted in
                    continuation.resume(returning: granted)
                }
            }
        @unknown default:
            return false
        }
    }

    private func startMeterLoop() {
        meterTask?.cancel()
        meterTask = Task { [weak self] in
            while !Task.isCancelled {
                try? await Task.sleep(for: .milliseconds(50))
                guard !Task.isCancelled, let self else { return }
                self.sampleMeter()
            }
        }
    }

    private func sampleMeter() {
        guard phase == .recording, let recorder else { return }
        recorder.updateMeters()
        let power = recorder.averagePower(forChannel: 0)
        samples.append(power)
        let now = Date()
        elapsed = now.timeIntervalSince(startedAt ?? now)
        meterLevel = max(0, min(1, (power + 55) / 50))
        if elapsed >= Self.maxDuration {
            finishRecording()
        }
    }

    private func finishRecording() {
        guard phase == .recording else { return }
        phase = .analyzing
        meterTask?.cancel()
        meterTask = nil
        let duration = max(0, Date().timeIntervalSince(startedAt ?? Date()))
        startedAt = nil
        if let recorder {
            self.recorder = nil
            recorder.stop()
        }
        meterLevel = 0
        elapsed = duration

        guard duration >= Self.minimumDuration, !samples.isEmpty else {
            features = nil
            phase = .failed("That was too quick. Tap the microphone and give your cat a moment to speak.")
            return
        }

        features = CatVoiceFeatureExtractor.features(
            fromMeters: samples,
            duration: duration,
            frameInterval: Self.sampleInterval
        )
        phase = .finished
        try? AVAudioSession.sharedInstance().setActive(false, options: [.notifyOthersOnDeactivation])
    }

    private func removeRecordingFile() {
        if let url = recordingURL {
            try? FileManager.default.removeItem(at: url)
        }
        recordingURL = nil
    }
}

extension CatVoiceRecorder: AVAudioRecorderDelegate {
    func audioRecorderDidFinishRecording(_ recorder: AVAudioRecorder, successfully flag: Bool) {
        guard phase == .recording else { return }
        if flag {
            finishRecording()
        } else {
            self.recorder = nil
            features = nil
            phase = .failed("The recording was interrupted. Please try again.")
        }
    }
}

extension CatVoiceRecorder: AVAudioPlayerDelegate {
    func audioPlayerDidFinishPlaying(_ player: AVAudioPlayer, successfully flag: Bool) {
        guard player === playbackPlayer else { return }
        playbackPlayer = nil
        isPlayingBack = false
        try? AVAudioSession.sharedInstance().setActive(false, options: [.notifyOthersOnDeactivation])
    }
}
