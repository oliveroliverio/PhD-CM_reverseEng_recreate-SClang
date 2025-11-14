// SuperCollider script to recreate the analyzed audio sample
// Execute with: sclang run_recreation.sc

(
// Boot server and wait for it to be ready
"Booting SuperCollider server...".postln;
s.boot;
s.sync;

// Define SynthDefs for different types of sounds
"Defining SynthDefs...".postln;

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
    env = EnvGen.kr(Env.adsr(attack, decay, sustain, release), doneAction: 2);
    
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
    env = EnvGen.kr(Env.adsr(attack, decay, sustain, release), doneAction: 2);
    
    // Band-pass filter centered around the spectral centroid
    filter = BPF.ar(sig, freq, 1/filterQ);
    filter = LPF.ar(filter, filterFreq);
    
    // Output
    Out.ar(0, Pan2.ar(filter * env * amp, pan));
}).add;

// Percussive synthesizer for transient content
SynthDef(\percussive, {
    |freq=200, amp=0.5, attack=0.001, decay=0.1, sustain=0.1, release=0.2, 
     filterFreq=1000, filterQ=1, pan=0|
    
    var sig, env, filter;
    
    // Mix of sine wave and noise for percussive character
    sig = Mix([
        SinOsc.ar(freq, 0, 0.7),
        WhiteNoise.ar(0.3)
    ]);
    
    // Sharp envelope for percussive sound
    env = EnvGen.kr(Env.adsr(attack, decay, sustain, release), doneAction: 2);
    
    // High-pass filter to remove low-end rumble
    filter = HPF.ar(sig, 80);
    filter = LPF.ar(filter, filterFreq);
    
    // Output
    Out.ar(0, Pan2.ar(filter * env * amp, pan));
}).add;

// Wait for SynthDefs to be added
s.sync;

// Function to load and parse the JSON parameters
~loadParameters = {
    var file, jsonString, parameters;
    
    "Loading parameters from sc_parameters_structural.json...".postln;
    
    // Try to read the structural parameters first
    file = File("sc_parameters_structural.json".standardizePath, "r");
    if(file.isNil, {
        "Structural parameters not found, trying original parameters...".postln;
        file = File("sc_parameters.json".standardizePath, "r");
    });
    
    if(file.notNil, {
        jsonString = file.readAllString;
        file.close;
        
        // Simple JSON parsing for SuperCollider
        parameters = jsonString.interpret;
        ("Loaded " ++ parameters.size ++ " segments").postln;
        parameters;
    }, {
        "ERROR: Could not find parameter files!".postln;
        [];
    });
};

// Function to play the recreated sequence
~playSequence = {
    var params, startTime;
    
    params = ~loadParameters.value;
    startTime = Main.elapsedTime;
    
    "Starting playback sequence...".postln;
    ("Total segments to play: " ++ params.size).postln;
    
    params.do({ |segmentParams, i|
        var synthType, delay;
        
        synthType = segmentParams[\synth_type].asSymbol;
        delay = segmentParams[\start_time];
        
        // Schedule each segment
        SystemClock.sched(delay, {
            ("Playing segment " ++ i ++ ": " ++ synthType ++ " at " ++ delay ++ "s").postln;
            
            Synth(synthType, [
                \freq, segmentParams[\frequency],
                \amp, segmentParams[\amplitude] * 0.5, // Scale amplitude
                \attack, segmentParams[\attack],
                \decay, segmentParams[\decay], 
                \sustain, segmentParams[\sustain],
                \release, segmentParams[\release],
                \filterFreq, segmentParams[\filter_freq],
                \filterQ, segmentParams[\filter_q]
            ]);
            
            nil; // Don't reschedule
        });
    });
    
    ("Sequence scheduled. Total duration: " ++ params.last[\start_time] ++ " seconds").postln;
};

// Auto-start the recreation
"SuperCollider Audio Recreation Ready!".postln;
"".postln;
"Starting automatic playback in 2 seconds...".postln;

// Start playback after a short delay
SystemClock.sched(2, {
    ~playSequence.value;
    nil;
});

// Keep the program running for the duration of the audio
SystemClock.sched(15, {
    "Playback complete. Exiting...".postln;
    0.exit;
});

)
