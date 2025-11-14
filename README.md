# Audio Reverse Engineering for SuperCollider Recreation

This project provides a complete workflow for analyzing audio samples and recreating them using SuperCollider synthesis techniques. The workflow combines Python-based audio analysis with SuperCollider sound synthesis to reverse engineer and recreate audio samples.

## Goal

The primary objective is to:
1. **Analyze** an audio sample using advanced signal processing techniques
2. **Segment** the audio into meaningful components based on onset detection
3. **Extract** relevant features for synthesis (spectral, temporal, and harmonic characteristics)
4. **Generate** SuperCollider synthesis parameters automatically
5. **Recreate** the original sound using multiple synthesizers playing in sequence

## Project Structure

```
├── README.md                 # This file
├── audio_analysis.ipynb      # Main Jupyter notebook for analysis
├── recreate_sample.sc        # SuperCollider synthesis code
├── mstephano.mp3            # Original audio sample
├── requirements.txt         # Python dependencies (auto-generated)
├── pyproject.toml           # UV project configuration
├── .gitignore               # Git ignore patterns
├── segments/                # Generated audio segments (created during analysis)
└── sc_parameters.json       # Generated synthesis parameters (created during analysis)
```

## Installation

### Prerequisites
- Python 3.8+ 
- [UV package manager](https://github.com/astral-sh/uv)
- [SuperCollider](https://supercollider.github.io/) 3.12+
- [Jupyter](https://jupyter.org/) (included in dependencies)

### Setup Instructions

1. **Clone or navigate to the project directory:**
   ```bash
   cd /path/to/PhD-CM_reverseEng_recreate-SClang
   ```

2. **Initialize Python environment with UV:**
   ```bash
   uv init && uv venv && source .venv/bin/activate && uv add librosa soundfile numpy matplotlib scipy jupyter ipykernel scikit-learn pandas seaborn
   ```

3. **Verify installation:**
   ```bash
   python -c "import librosa, numpy, matplotlib; print('All packages installed successfully')"
   ```

## Execution Workflow

### Phase 1: Audio Analysis (Python)

1. **Activate the virtual environment:**
   ```bash
   source .venv/bin/activate
   ```

2. **Start Jupyter notebook:**
   ```bash
   jupyter notebook
   ```

3. **Open and run `audio_analysis.ipynb`:**
   - Execute all cells in sequence
   - The notebook will:
     - Load and analyze the audio sample
     - Perform onset detection and segmentation
     - Extract spectral and temporal features
     - Cluster segments by similarity
     - Generate SuperCollider synthesis parameters
     - Export individual segments as reference audio files

4. **Generated outputs:**
   - `sc_parameters.json` - Synthesis parameters for SuperCollider
   - `segments/` directory - Individual audio segments
   - Various plots and analysis visualizations

### Phase 2: Sound Recreation (SuperCollider)

1. **Start SuperCollider:**
   ```bash
   sclang  # or open SuperCollider IDE
   ```

2. **Load the synthesis code:**
   ```supercollider
   // In SuperCollider, load the file:
   "recreate_sample.sc".loadPaths;
   ```

3. **Execute the recreation workflow:**
   ```supercollider
   // Boot the audio server
   s.boot;
   
   // Load and execute the SynthDef definitions
   // (Copy and paste the SynthDef section from recreate_sample.sc)
   
   // Play the recreated sequence
   ~playSequence.value;
   ```

## Technical Details

### Audio Analysis Features

The Python analysis extracts the following features for each audio segment:

- **Temporal Features:**
  - Duration, RMS amplitude, peak amplitude
  - Zero-crossing rate
  - Onset detection and timing

- **Spectral Features:**
  - Spectral centroid (brightness)
  - Spectral rolloff (energy distribution)
  - Spectral bandwidth (spread)
  - MFCCs (timbral characteristics)
  - Chroma features (harmonic content)

- **Pitch Analysis:**
  - Fundamental frequency estimation
  - Harmonic content analysis

### SuperCollider Synthesis

Three main synthesis types are used based on audio characteristics:

1. **Tonal Synthesizer** (`\tonal`):
   - For harmonic/melodic content
   - Uses sine and saw oscillators
   - Frequency based on detected fundamental

2. **Noise Synthesizer** (`\noise`):
   - For textural/noisy content
   - Filtered white noise
   - Band-pass filtering around spectral centroid

3. **Percussive Synthesizer** (`\percussive`):
   - For transient/rhythmic content
   - Impulse + sine wave combination
   - Sharp attack envelopes

### Parameter Mapping

The analysis automatically maps audio features to synthesis parameters:

- **Frequency:** Fundamental frequency or spectral centroid
- **Amplitude:** Peak amplitude with normalization
- **Envelope:** ADSR derived from segment duration and energy profile
- **Filtering:** Cutoff frequency from spectral rolloff, Q from bandwidth ratio

## Customization and Tweaking

### Modifying Analysis Parameters

In `audio_analysis.ipynb`, adjust these parameters for different analysis results:

```python
# Onset detection sensitivity
onset_frames = librosa.onset.onset_detect(y=y, sr=sr, hop_length=hop_length, 
                                          delta=0.1, units='time')

# Clustering parameters
n_clusters = 5  # Adjust based on desired granularity

# Feature extraction window sizes
hop_length = 512    # Smaller = more temporal resolution
frame_length = 2048 # Larger = better frequency resolution
```

### Modifying SuperCollider Synthesis

In `recreate_sample.sc`, customize the synthesizers:

```supercollider
// Add effects to any synthesizer
SynthDef(\tonal, {
    // ... existing code ...
    
    // Add reverb
    sig = FreeVerb.ar(sig, mix: 0.3, room: 0.5);
    
    // Add distortion
    sig = (sig * 3).tanh;
    
    // ... rest of code ...
});
```

### Manual Parameter Override

If automatic parameter generation doesn't work well, manually edit `sc_parameters.json` or use the `~playManual` function in SuperCollider with custom parameters.

## Troubleshooting

### Common Issues

1. **"Module not found" errors:**
   ```bash
   source .venv/bin/activate  # Ensure virtual environment is active
   uv add <missing-package>   # Install missing packages
   ```

2. **SuperCollider JSON parsing issues:**
   - Use the `~playManual` function instead
   - Manually copy parameters from the notebook output

3. **Audio file not found:**
   - Ensure `mstephano.mp3` is in the project root
   - Check file permissions

4. **SuperCollider server boot issues:**
   ```supercollider
   s.quit;   // Quit existing server
   s.boot;   // Restart
   ```

### Performance Optimization

- For long audio files, increase `hop_length` in the analysis
- Reduce the number of clusters for simpler recreation
- Use shorter segments by adjusting onset detection sensitivity

## Terminal Commands Reference

```bash
# Environment setup
uv init && uv venv && source .venv/bin/activate

# Install packages
uv add librosa soundfile numpy matplotlib scipy jupyter ipykernel scikit-learn pandas seaborn

# Start Jupyter
jupyter notebook

# Activate environment (subsequent sessions)
source .venv/bin/activate

# SuperCollider from command line
sclang recreate_sample.sc
```

## File Dependencies

- **Input:** `mstephano.mp3` (original audio sample)
- **Generated:** `sc_parameters.json` (synthesis parameters)
- **Generated:** `segments/*.wav` (individual audio segments)
- **Output:** Recreated audio through SuperCollider synthesis

## Next Steps

1. Run the analysis notebook to understand your audio sample
2. Listen to the generated segments to verify segmentation quality
3. Execute the SuperCollider code to hear the recreation
4. Iterate on parameters to improve accuracy
5. Add effects and post-processing for enhanced realism

## Contributing

To extend this workflow:
- Add new synthesis types in SuperCollider
- Implement additional audio features in Python
- Create automated parameter optimization routines
- Add real-time performance capabilities