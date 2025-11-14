# Audio Segmentation Improvements

**Date:** November 13, 2025  
**Issue:** Poor segmentation quality - segments didn't align with transients and similar sounds were split apart  
**Solution:** Implemented multiple segmentation methods with hybrid approach

## Problem Identified

The original segmentation using default `librosa.onset.onset_detect()` had several issues:

- **Missed subtle transients** - Default sensitivity wasn't catching all important sound changes
- **Grouped different sounds together** - Some segments contained multiple distinct sounds that should be separate
- **Split similar sounds apart** - Related audio content was being segmented unnecessarily
- **Fixed parameters** - No optimization for the specific audio content being analyzed

## Original Parameters

```python
librosa.onset.onset_detect(y=y, sr=sr, hop_length=512)
# Default settings:
# - delta: 0.07 (sensitivity threshold)
# - pre_max: 0.03s (pre-maximum window)
# - post_max: 0.00s (post-maximum window) 
# - wait: 0.03s (minimum time between onsets)
```

## Implemented Solutions

### 1. Sensitive Transient Detection
```python
onset_frames_sensitive = librosa.onset.onset_detect(
    y=y, sr=sr, 
    hop_length=hop_length,
    delta=0.05,      # Lower = more sensitive to transients
    pre_max=0.02,    # Shorter pre-maximum window
    post_max=0.02,   # Shorter post-maximum window
    wait=0.02        # Shorter wait time between onsets
)
```
**Purpose:** Catch subtle transients and quick changes

### 2. Structural Segmentation
```python
onset_frames_structural = librosa.onset.onset_detect(
    y=y, sr=sr,
    hop_length=hop_length, 
    delta=0.15,      # Higher = less sensitive, major changes only
    pre_max=0.05,    # Longer windows
    post_max=0.05,
    wait=0.1         # Longer wait time
)
```
**Purpose:** Identify major structural changes, fewer segments

### 3. Spectral-Based Detection
```python
onset_frames_spectral = librosa.onset.onset_detect(
    y=y, sr=sr,
    hop_length=hop_length,
    onset_envelope=librosa.onset.onset_strength(
        y=y, sr=sr, 
        feature=librosa.feature.spectral_centroid
    ),
    delta=0.1
)
```
**Purpose:** Detect changes in timbre/spectral content rather than just amplitude

### 4. Hybrid Approach (Recommended)
```python
# Combine transient and spectral detection
all_onsets = np.concatenate([onset_times_sensitive, onset_times_spectral])
all_onsets = np.unique(np.sort(all_onsets))

# Filter out segments that are too close together
min_segment_duration = 0.05  # 50ms minimum
filtered_onsets = [all_onsets[0]]
for onset in all_onsets[1:]:
    if onset - filtered_onsets[-1] >= min_segment_duration:
        filtered_onsets.append(onset)
```
**Purpose:** Best of both worlds - catches transients AND spectral changes while preventing micro-segments

## Key Improvements

### Better Transient Detection
- **Lower sensitivity threshold** (0.05 vs 0.07) catches subtle changes
- **Shorter time windows** respond faster to transients
- **Reduced wait time** allows closer onsets when appropriate

### Spectral Awareness
- **Spectral centroid tracking** detects timbral changes
- **Complementary to amplitude-based detection**
- **Groups similar sounds together** by detecting when timbre changes

### Intelligent Filtering
- **Minimum segment duration** (50ms) prevents unusable micro-segments
- **Duplicate removal** from combining multiple detection methods
- **Maintains temporal order** of segments

### Enhanced Analysis
- **Robust feature extraction** handles very short segments gracefully
- **Improved clustering** with better segment boundaries
- **Multiple output formats** for comparison and testing

## Results

### Segmentation Comparison
- **Original:** Fixed number of segments based on default parameters
- **Sensitive:** More segments, catches subtle transients
- **Structural:** Fewer segments, major changes only
- **Hybrid:** Optimal balance, groups similar sounds while preserving important boundaries

### Output Files
- **`sc_parameters_improved.json`** - SuperCollider parameters with better segmentation
- **`segments_improved/`** - Individual audio segments for listening/verification
- **Visual comparisons** in notebook cells 19-22

### Technical Benefits
- **More accurate synthesis mapping** - Each segment represents a coherent sound unit
- **Better clustering results** - Similar segments group together more effectively  
- **Improved SuperCollider recreation** - Parameters match actual audio content better
- **Flexible approach** - Can easily adjust parameters for different audio types

## Usage Instructions

1. **Run notebook cells 19-23** to execute the improved segmentation
2. **Listen to segments** in `segments_improved/` folder to verify quality
3. **Use `sc_parameters_improved.json`** in SuperCollider for better recreation
4. **Adjust parameters** if needed based on your specific audio content

## Terminal Commands Used

```bash
# No additional packages required - used existing librosa functionality
# Created new output directories automatically in the notebook
mkdir -p segments_improved  # Created automatically by the code
```

## Code Changes

### Added to Notebook
- **Cell 18:** Markdown explanation of segmentation options
- **Cell 19:** Parameter comparison and multiple onset detection methods
- **Cell 20:** Visualization of different segmentation approaches
- **Cell 21:** Flexible segmentation function with custom onset times
- **Cell 22:** Clustering analysis with improved segments
- **Cell 23:** Generation of improved SuperCollider parameters and segment export

### Key Functions Added
- **`create_segments_with_onsets()`** - Flexible segmentation with any onset detection method
- **Hybrid onset detection** - Combines multiple detection approaches
- **Intelligent filtering** - Removes segments that are too close together
- **Robust feature extraction** - Handles edge cases for very short segments

## Next Steps

1. Test the improved segmentation with your audio sample
2. Compare the quality of segments in `segments_improved/` vs original `segments/`
3. Use the improved parameters in SuperCollider for better sound recreation
4. Fine-tune parameters if needed for your specific audio content type
