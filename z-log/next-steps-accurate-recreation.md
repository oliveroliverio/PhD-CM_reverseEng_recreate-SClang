# Next Steps: Accurate Audio Recreation

**Date:** November 13, 2025  
**Issue:** Current recreation produces basic tones that don't match original audio character  
**Goal:** Develop accurate sound recreation through improved analysis and synthesis

## Current Problems Identified

### 1. SuperCollider Shutdown Issue
- **Problem:** `pkill -f sclang` doesn't stop audio playback
- **Cause:** SuperCollider server (`scsynth`) runs independently from language (`sclang`)
- **Solution:** Kill the server process directly

```bash
# Find and kill SuperCollider server
ps aux | grep scsynth
kill [process_id]

# Or use SuperCollider's built-in quit
# In SuperCollider: s.quit;
```

### 2. Sound Quality Issues
- **Problem:** Recreation sounds like basic tone overlay, not like original
- **Cause:** Oversimplified synthesis approach missing key audio characteristics
- **Impact:** Fails to capture the actual sonic character of the source material

## Improvement Strategy

### Phase 1: Enhanced Audio Analysis (High Priority)

#### 1.1 Spectral Envelope Analysis
- **Current:** Only using spectral centroid, rolloff, bandwidth
- **Needed:** Full spectral envelope capture per segment
- **Implementation:**
  ```python
  # Extract spectral envelope for each segment
  spectral_envelope = librosa.feature.melspectrogram(y=segment_audio, sr=sr, n_mels=20)
  spectral_shape = np.mean(spectral_envelope, axis=1)  # Average over time
  ```

#### 1.2 Harmonic vs Transient Separation
- **Current:** Basic onset detection only
- **Needed:** Separate harmonic and transient components
- **Implementation:**
  ```python
  # Use librosa's harmonic-percussive separation
  y_harmonic, y_percussive = librosa.effects.hpss(segment_audio)
  harmonic_ratio = np.mean(y_harmonic**2) / np.mean(segment_audio**2)
  ```

#### 1.3 Temporal Envelope Analysis
- **Current:** Simple ADSR estimation
- **Needed:** Detailed amplitude envelope tracking
- **Implementation:**
  ```python
  # Extract detailed envelope
  envelope = librosa.onset.onset_strength(y=segment_audio, sr=sr)
  envelope_shape = scipy.signal.resample(envelope, 100)  # Normalize to 100 points
  ```

#### 1.4 Noise Characteristics
- **Current:** Basic zero-crossing rate
- **Needed:** Noise type classification and spectral noise analysis
- **Implementation:**
  ```python
  # Analyze noise characteristics
  noise_floor = np.percentile(np.abs(segment_audio), 10)
  spectral_flatness = librosa.feature.spectral_flatness(y=segment_audio, sr=sr)
  ```

### Phase 2: Advanced Synthesis Techniques (High Priority)

#### 2.1 Spectral Resynthesis
- **Current:** Basic oscillator + filter
- **Needed:** Spectral envelope-based synthesis
- **SuperCollider Implementation:**
  ```supercollider
  // Multi-band spectral synthesis
  SynthDef(\spectral, {
      |freqs=#[100,200,400,800,1600,3200,6400], 
       amps=#[1,0.8,0.6,0.4,0.2,0.1,0.05], 
       attack=0.01, release=0.5|
      
      var sig, env;
      env = EnvGen.kr(Env.perc(attack, release), doneAction: 2);
      
      // Multi-oscillator spectral synthesis
      sig = Mix(
          freqs.collect({ |freq, i|
              SinOsc.ar(freq, 0, amps[i] * env)
          })
      );
      
      Out.ar(0, Pan2.ar(sig * 0.1));
  }).add;
  ```

#### 2.2 Granular Synthesis for Textures
- **Current:** Simple noise generator
- **Needed:** Granular synthesis for complex textures
- **Implementation:**
  ```supercollider
  SynthDef(\granular, {
      |bufnum, rate=1, pos=0, dur=0.1, density=10, amp=0.5|
      
      var sig, trig, env;
      env = EnvGen.kr(Env.perc(0.01, 2), doneAction: 2);
      trig = Impulse.kr(density);
      
      sig = TGrains.ar(2, trig, bufnum, rate, pos, dur, 0, amp * env);
      Out.ar(0, sig);
  }).add;
  ```

#### 2.3 Physical Modeling for Percussive Elements
- **Current:** Basic sine + noise mix
- **Needed:** Physical modeling synthesis
- **Implementation:**
  ```supercollider
  SynthDef(\physical, {
      |freq=200, decay=0.5, brightness=0.5, amp=0.5|
      
      var sig, env, exciter;
      env = EnvGen.kr(Env.perc(0.001, decay), doneAction: 2);
      
      // Physical modeling approach
      exciter = WhiteNoise.ar(1) * EnvGen.kr(Env.perc(0.001, 0.01));
      sig = Klank.ar(`[[freq, freq*1.5, freq*2.1], [1, 0.7, 0.3], [decay, decay*0.8, decay*0.6]], exciter);
      sig = LPF.ar(sig, freq * (1 + brightness));
      
      Out.ar(0, Pan2.ar(sig * env * amp));
  }).add;
  ```

### Phase 3: Machine Learning Enhancement (Medium Priority)

#### 3.1 Segment Classification
- **Goal:** Automatically classify segments into synthesis types
- **Implementation:**
  ```python
  from sklearn.ensemble import RandomForestClassifier
  
  # Train classifier on segment features
  features = ['spectral_centroid', 'harmonic_ratio', 'spectral_flatness', 'envelope_shape']
  labels = ['tonal', 'noise', 'percussive', 'hybrid']
  
  classifier = RandomForestClassifier()
  classifier.fit(training_features, training_labels)
  ```

#### 3.2 Parameter Optimization
- **Goal:** Optimize synthesis parameters to match original segments
- **Implementation:**
  ```python
  from scipy.optimize import minimize
  
  def synthesis_error(params, target_spectrum):
      # Generate synthetic audio with params
      # Compare spectrum to target
      return spectral_distance
  
  optimal_params = minimize(synthesis_error, initial_params, args=(target_spectrum,))
  ```

### Phase 4: Implementation Roadmap

#### Week 1: Enhanced Analysis
1. **Day 1-2:** Implement spectral envelope analysis
2. **Day 3-4:** Add harmonic/transient separation
3. **Day 5-7:** Develop temporal envelope tracking

#### Week 2: Improved Synthesis
1. **Day 1-3:** Create spectral resynthesis SynthDefs
2. **Day 4-5:** Implement granular synthesis
3. **Day 6-7:** Add physical modeling synths

#### Week 3: Integration & Testing
1. **Day 1-3:** Integrate new analysis with synthesis
2. **Day 4-5:** A/B testing against original audio
3. **Day 6-7:** Parameter refinement and optimization

### Phase 5: Validation Metrics

#### Objective Measures
- **Spectral Distance:** Compare FFT of original vs recreation
- **Perceptual Distance:** Use psychoacoustic models
- **Temporal Correlation:** Compare envelope shapes

#### Implementation
```python
def validate_recreation(original, recreation, sr):
    # Spectral comparison
    orig_spec = librosa.stft(original)
    rec_spec = librosa.stft(recreation)
    spectral_error = np.mean(np.abs(orig_spec - rec_spec))
    
    # Perceptual comparison
    orig_mfcc = librosa.feature.mfcc(y=original, sr=sr)
    rec_mfcc = librosa.feature.mfcc(y=recreation, sr=sr)
    perceptual_error = np.mean(np.abs(orig_mfcc - rec_mfcc))
    
    return spectral_error, perceptual_error
```

## Immediate Action Items

### 1. Fix SuperCollider Shutdown (Today)
```bash
# Create shutdown script
echo 's.quit; 0.exit;' > shutdown.sc
sclang shutdown.sc

# Or find and kill server process
ps aux | grep scsynth
kill [process_id]
```

### 2. Enhanced Segmentation Analysis (This Week)
- Run notebook cells 21-23 to get structural segmentation working
- Add spectral envelope extraction to each segment
- Implement harmonic/transient separation

### 3. Improved Synthesis (Next Week)
- Create multi-band spectral synthesis SynthDef
- Test with one segment first before full recreation
- Compare results with original audio

### 4. Iterative Refinement (Ongoing)
- A/B test each improvement
- Measure objective similarity metrics
- Refine parameters based on listening tests

## Expected Outcomes

### Short Term (1-2 weeks)
- Recreation that captures basic spectral character of original
- Proper harmonic vs percussive element separation
- Significantly improved tonal accuracy

### Medium Term (3-4 weeks)
- Recreation that sounds recognizably similar to original
- Automated parameter optimization
- Robust synthesis pipeline

### Long Term (1-2 months)
- High-fidelity recreation suitable for musical use
- Generalizable approach for any audio sample
- Publication-ready methodology

## Technical Debt & Considerations

### Current Limitations
- JSON parsing complexity in SuperCollider
- Limited real-time parameter control
- No cross-fade between segments

### Future Improvements
- Real-time parameter morphing
- Segment cross-fading for smooth transitions
- Interactive parameter adjustment interface
- GPU-accelerated analysis for longer audio files

## Success Criteria

1. **Perceptual Similarity:** Recreation sounds recognizably like original to human listeners
2. **Spectral Accuracy:** <20% spectral distance from original
3. **Temporal Accuracy:** Envelope shapes match within 15% error
4. **Musical Usability:** Recreation can be used as musical material
5. **Generalizability:** Approach works on different types of audio samples
