// SuperCollider code to recreate the analyzed audio sample
// This file can be executed from command line: sclang recreate_sample.sc

// Main execution block
(

// Define SynthDefs for different types of sounds
(
// Tonal synthesizer for harmonic content
SynthDef(\tonal, {
    |freq=440, amp=0.5, attack=0.01, decay=0.3, sustain=0.5, release=0.5, 
     filterFreq=1000, filterQ=1, pan=0|
    
    var sig, env, filter;
    
    // Oscillator with slight detuning for richness
    sig = Mix([
        SinOsc.ar(freq, 0, 0.6),
        SinOsc.ar(freq * 1.005, 0, 0.3),
        Saw.ar(freq, 0.2)
    ]);
    
    // ADSR envelope
    env = EnvGen.kr(
        Env.adsr(attack, decay, sustain, release),
        gate: 1,
        doneAction: Done.freeSelf
    );
    
    // Low-pass filter
    filter = LPF.ar(sig, filterFreq, filterQ);
    
    // Output
    Out.ar(0, Pan2.ar(filter * env * amp, pan));
}).add;

// Noise synthesizer for noisy/textural content
SynthDef(\noise, {
    |freq=1000, amp=0.5, attack=0.01, decay=0.3, sustain=0.5, release=0.5,
     filterFreq=1000, filterQ=1, pan=0|
    
    var sig, env, filter;
    
    // Filtered noise
    sig = WhiteNoise.ar(1);
    
    // ADSR envelope
    env = EnvGen.kr(
        Env.adsr(attack, decay, sustain, release),
        gate: 1,
        doneAction: Done.freeSelf
    );
    
    // Band-pass filter centered around the spectral centroid
    filter = BPF.ar(sig, filterFreq, 1/filterQ);
    
    // Output
    Out.ar(0, Pan2.ar(filter * env * amp, pan));
}).add;

// Percussive synthesizer for transient content
SynthDef(\percussive, {
    |freq=200, amp=0.5, attack=0.001, decay=0.1, sustain=0.1, release=0.2,
     filterFreq=1000, filterQ=1, pan=0|
    
    var sig, env, filter, click;
    
    // Combination of sine wave and click
    sig = SinOsc.ar(freq, 0, 0.7);
    click = Impulse.ar(0) * WhiteNoise.ar(0.3);
    sig = sig + click;
    
    // Sharp envelope for percussive character
    env = EnvGen.kr(
        Env.perc(attack, decay + release),
        gate: 1,
        doneAction: Done.freeSelf
    );
    
    // High-pass filter to remove low-end rumble
    filter = HPF.ar(sig, 80);
    filter = LPF.ar(filter, filterFreq);
    
    // Output
    Out.ar(0, Pan2.ar(filter * env * amp, pan));
}).add;
)

// Function to load and parse the JSON parameters
(
~loadParameters = {
    var file, jsonString, parameters;
    
    // Read the JSON file
    file = File("sc_parameters.json".standardizePath, "r");
    jsonString = file.readAllString;
    file.close;
    
    // Parse JSON (simple parsing for SuperCollider)
    // Note: This is a simplified approach. In practice, you might want to use
    // a proper JSON parsing library or manually format the data
    parameters = jsonString.interpret;
    parameters;
};
)

// Function to play the recreated sequence
(
~playSequence = {
    var params, routine;
    
    // Load parameters
    params = ~loadParameters.value;
    
    // Create a routine to play each segment at the correct time
    routine = Routine({
        params.do({ |segmentParams|
            var synthType, synthArgs;
            
            // Wait until the correct start time
            segmentParams[\start_time].wait;
            
            // Determine synth type and arguments
            synthType = segmentParams[\synth_type].asSymbol;
            synthArgs = [
                \freq, segmentParams[\frequency],
                \amp, segmentParams[\amplitude] * 0.5, // Scale amplitude
                \attack, segmentParams[\attack],
                \decay, segmentParams[\decay],
                \sustain, segmentParams[\sustain],
                \release, segmentParams[\release],
                \filterFreq, segmentParams[\filter_freq],
                \filterQ, segmentParams[\filter_q]
            ];
            
            // Play the synth
            Synth(synthType, synthArgs);
            
            // Post information
            ("Playing segment" + segmentParams[\segment_id] + 
             "- Type:" + synthType + 
             "- Freq:" + segmentParams[\frequency].round(0.1) + "Hz").postln;
        });
    });
    
    // Play the routine
    routine.play;
};
)

// Alternative manual playback function (if JSON parsing doesn't work)
(
~playManual = {
    // Example manual sequence - replace with actual analyzed parameters
    var segments = [
        (type: \tonal, start: 0.0, freq: 220, amp: 0.3, dur: 0.5),
        (type: \noise, start: 0.5, freq: 1000, amp: 0.2, dur: 0.3),
        (type: \percussive, start: 0.8, freq: 400, amp: 0.4, dur: 0.2),
        // Add more segments based on your analysis...
    ];
    
    Routine({
        segments.do({ |seg|
            seg.start.wait;
            Synth(seg.type, [
                \freq, seg.freq,
                \amp, seg.amp,
                \attack, 0.01,
                \decay, seg.dur * 0.3,
                \sustain, 0.3,
                \release, seg.dur * 0.6
            ]);
            ("Playing" + seg.type + "at" + seg.freq + "Hz").postln;
        });
    }).play;
};
)

// Instructions for use:
"
USAGE INSTRUCTIONS:

1. First, run the Python analysis notebook to generate 'sc_parameters.json'
2. Boot the SuperCollider server: s.boot;
3. Execute the SynthDef definitions above
4. Try to play the sequence: ~playSequence.value;
5. If JSON parsing fails, use: ~playManual.value;

MANUAL TWEAKING:
- Adjust individual synth parameters by modifying the SynthDefs
- Change the amplitude scaling in ~playSequence for overall volume
- Add effects like reverb or delay for more realistic recreation

EXAMPLE INDIVIDUAL SYNTH TESTING:
Synth(\\tonal, [\\freq, 440, \\amp, 0.3]);
Synth(\\noise, [\\freq, 1000, \\amp, 0.2]);
Synth(\\percussive, [\\freq, 200, \\amp, 0.4]);
".postln;
