// Simple SuperCollider recreation script
// Execute with: sclang simple_recreation.sc

(
"Starting SuperCollider Audio Recreation...".postln;

// Boot server with callback
s.waitForBoot({
    "Server booted successfully!".postln;
    
    // Define SynthDefs
    SynthDef(\tonal, {
        |freq=440, amp=0.5, attack=0.01, decay=0.3, sustain=0.5, release=0.5, 
         filterFreq=1000, filterQ=1, pan=0|
        
        var sig, env, filter;
        
        sig = Mix([
            SinOsc.ar(freq, 0, 0.6),
            SinOsc.ar(freq * 1.005, 0, 0.3),
            Saw.ar(freq, 0.2)
        ]);
        
        env = EnvGen.kr(Env.adsr(attack, decay, sustain, release), doneAction: 2);
        filter = LPF.ar(sig, filterFreq, filterQ);
        
        Out.ar(0, Pan2.ar(filter * env * amp, pan));
    }).add;

    SynthDef(\noise, {
        |freq=1000, amp=0.5, attack=0.01, decay=0.3, sustain=0.5, release=0.5, 
         filterFreq=1000, filterQ=1, pan=0|
        
        var sig, env, filter;
        
        sig = WhiteNoise.ar(1);
        env = EnvGen.kr(Env.adsr(attack, decay, sustain, release), doneAction: 2);
        filter = BPF.ar(sig, freq, 1/filterQ);
        filter = LPF.ar(filter, filterFreq);
        
        Out.ar(0, Pan2.ar(filter * env * amp, pan));
    }).add;

    SynthDef(\percussive, {
        |freq=200, amp=0.5, attack=0.001, decay=0.1, sustain=0.1, release=0.2, 
         filterFreq=1000, filterQ=1, pan=0|
        
        var sig, env, filter;
        
        sig = Mix([
            SinOsc.ar(freq, 0, 0.7),
            WhiteNoise.ar(0.3)
        ]);
        
        env = EnvGen.kr(Env.adsr(attack, decay, sustain, release), doneAction: 2);
        filter = HPF.ar(sig, 80);
        filter = LPF.ar(filter, filterFreq);
        
        Out.ar(0, Pan2.ar(filter * env * amp, pan));
    }).add;
    
    "SynthDefs loaded!".postln;
    
    // Wait a moment for SynthDefs to be ready, then start playback
    SystemClock.sched(1, {
        "Starting audio recreation...".postln;
        
        // Simple test sequence - play a few test sounds
        Synth(\tonal, [\freq, 440, \amp, 0.3, \attack, 0.01, \release, 1]);
        
        SystemClock.sched(2, {
            Synth(\noise, [\freq, 1000, \amp, 0.2, \attack, 0.1, \release, 0.5]);
            nil;
        });
        
        SystemClock.sched(4, {
            Synth(\percussive, [\freq, 200, \amp, 0.4, \attack, 0.001, \release, 0.3]);
            nil;
        });
        
        SystemClock.sched(6, {
            "Test sequence complete!".postln;
            "To load and play the full analyzed audio, run the full recreation script.".postln;
            nil;
        });
        
        nil;
    });
});

)
