// SuperCollider script to play the structural segmentation
// Execute with: sclang play_structural.sc

(
"Loading Structural Audio Recreation...".postln;

s.waitForBoot({
    "Server ready! Loading SynthDefs...".postln;
    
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
    
    // Load structural parameters
    SystemClock.sched(1, {
        var params;
        
        "Loading structural parameters...".postln;
        
        // Hardcoded structural parameters (since JSON parsing is complex in SC)
        // These are from the structural segmentation analysis
        params = [
            // segment_id: 0, start: 0.0, duration: 0.43, type: tonal, freq: 728, cluster: 3
            [\tonal, 0.0, 728.012, 0.411, 0.01, 0.101, 0.861, 0.202, 1857.6, 1.36],
            // segment_id: 1, start: 0.43, duration: 0.72, type: tonal, freq: 257, cluster: 3  
            [\tonal, 0.43, 257.443, 0.376, 0.01, 0.042, 0.754, 0.084, 2888.8, 1.83],
            // segment_id: 2, start: 1.11, duration: 1.35, type: tonal, freq: 404, cluster: 0
            [\tonal, 1.11, 404.055, 0.493, 0.01, 0.275, 0.888, 0.550, 6381.1, 2.16],
            // segment_id: 3, start: 2.46, duration: 0.54, type: tonal, freq: 575, cluster: 1
            [\tonal, 2.46, 575.167, 0.484, 0.01, 0.077, 0.946, 0.153, 4298.2, 1.74],
            // segment_id: 4, start: 4.46, duration: 0.51, type: tonal, freq: 191, cluster: 3
            [\tonal, 4.46, 191.413, 0.457, 0.01, 0.118, 0.912, 0.237, 4014.4, 1.43],
            // segment_id: 5, start: 5.48, duration: 1.16, type: tonal, freq: 180, cluster: 0
            [\tonal, 5.48, 180.202, 0.462, 0.01, 0.233, 0.724, 0.467, 5623.9, 1.53],
            // segment_id: 6, start: 7.58, duration: 0.88, type: tonal, freq: 856, cluster: 2
            [\tonal, 7.58, 856.769, 0.520, 0.01, 0.505, 0.418, 1.010, 3222.6, 1.22],
            // segment_id: 7, start: 10.15, duration: 0.49, type: tonal, freq: 259, cluster: 1
            [\tonal, 10.15, 259.135, 0.446, 0.01, 0.146, 0.876, 0.293, 4148.4, 1.27],
            // segment_id: 8, start: 10.63, duration: 1.44, type: tonal, freq: 419, cluster: 4
            [\tonal, 10.63, 418.639, 0.250, 0.01, 0.432, 0.320, 0.864, 1497.0, 1.19],
            // segment_id: 9, start: 12.07, duration: 0.16, type: tonal, freq: 1180, cluster: 2
            [\tonal, 12.07, 1180.333, 0.191, 0.01, 0.049, 0.198, 0.098, 5564.2, 2.59],
            // segment_id: 10, start: 12.29, duration: 0.87, type: tonal, freq: 211, cluster: 4
            [\tonal, 12.29, 211.131, 0.446, 0.01, 0.262, 0.636, 0.524, 7460.1, 1.45]
        ];
        
        ("Loaded " ++ params.size ++ " structural segments").postln;
        "Starting playback in 2 seconds...".postln;
        
        SystemClock.sched(2, {
            "Playing structural recreation...".postln;
            
            params.do({ |segmentData, i|
                var synthType, startTime, freq, amp, attack, decay, sustain, release, filterFreq, filterQ;
                
                synthType = segmentData[0];
                startTime = segmentData[1];
                freq = segmentData[2];
                amp = segmentData[3] * 0.3; // Scale down amplitude
                attack = segmentData[4];
                decay = segmentData[5];
                sustain = segmentData[6];
                release = segmentData[7];
                filterFreq = segmentData[8];
                filterQ = segmentData[9];
                
                SystemClock.sched(startTime, {
                    ("Segment " ++ i ++ ": " ++ synthType ++ " @ " ++ freq.round(1) ++ "Hz").postln;
                    
                    Synth(synthType, [
                        \freq, freq,
                        \amp, amp,
                        \attack, attack,
                        \decay, decay,
                        \sustain, sustain,
                        \release, release,
                        \filterFreq, filterFreq,
                        \filterQ, filterQ.clip(0.1, 10)
                    ]);
                    
                    nil;
                });
            });
            
            // Schedule completion message
            SystemClock.sched(15, {
                "Structural recreation complete!".postln;
                "".postln;
                "This used only " ++ params.size ++ " synths instead of 51!".postln;
                nil;
            });
            
            nil;
        });
        
        nil;
    });
});

)
