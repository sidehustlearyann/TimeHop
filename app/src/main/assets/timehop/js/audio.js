(function () {
  class SoundEngine {
    constructor() {
      this.ctx = null;
      this.musicTimer = null;
      this.musicStep = 0;
      this.sfxEnabled = true;
      this.musicEnabled = true;
      this.currentEra = 'dino';
    }

    ensureContext() {
      if (!this.ctx) {
        const AudioCtx = window.AudioContext || window.webkitAudioContext;
        if (AudioCtx) {
          this.ctx = new AudioCtx();
        }
      }
      if (this.ctx && this.ctx.state === 'suspended') {
        this.ctx.resume().catch(() => {});
      }
    }

    setConfig(sfx, music) {
      this.sfxEnabled = sfx;
      this.musicEnabled = music;
      if (!music) {
        this.stopMusic();
      }
    }

    tone(freq, duration = 0.12, type = 'sine', gainVal = 0.12, slideTo = null) {
      if (!this.sfxEnabled) return;
      try {
        this.ensureContext();
        if (!this.ctx) return;
        const now = this.ctx.currentTime;
        const osc = this.ctx.createOscillator();
        const gain = this.ctx.createGain();
        osc.type = type;
        osc.frequency.setValueAtTime(freq, now);
        if (slideTo) {
          osc.frequency.exponentialRampToValueAtTime(slideTo, now + duration);
        }
        gain.gain.setValueAtTime(gainVal, now);
        gain.gain.exponentialRampToValueAtTime(0.001, now + duration);
        osc.connect(gain);
        gain.connect(this.ctx.destination);
        osc.start(now);
        osc.stop(now + duration);
      } catch (_) {}
    }

    playClick() { this.tone(540, 0.06, 'triangle', 0.08); }
    playJump() { this.tone(300, 0.16, 'sine', 0.12, 620); }
    playCoin() {
      this.tone(880, 0.08, 'sine', 0.1);
      setTimeout(() => this.tone(1174, 0.12, 'sine', 0.1), 65);
    }
    playCrystal() {
      this.tone(659, 0.09, 'triangle', 0.12);
      setTimeout(() => this.tone(880, 0.09, 'triangle', 0.12), 75);
      setTimeout(() => this.tone(1318, 0.16, 'triangle', 0.13), 150);
    }
    playEgg() {
      this.tone(523, 0.08, 'sine', 0.11);
      setTimeout(() => this.tone(659, 0.08, 'sine', 0.11), 65);
      setTimeout(() => this.tone(784, 0.14, 'sine', 0.12), 130);
    }
    playCheckpoint() {
      this.tone(587, 0.1, 'triangle', 0.12);
      setTimeout(() => this.tone(880, 0.16, 'triangle', 0.12), 90);
    }
    playHurt() { this.tone(240, 0.2, 'sawtooth', 0.09, 110); }
    playStomp() { this.tone(260, 0.12, 'square', 0.08, 440); }
    playPuzzleWin() {
      [523, 659, 784, 1046].forEach((f, idx) => {
        setTimeout(() => this.tone(f, 0.15, 'triangle', 0.12), idx * 80);
      });
    }
    playWinFanfare() {
      [523, 659, 784, 1046, 1318].forEach((f, idx) => {
        setTimeout(() => this.tone(f, 0.2, 'triangle', 0.13), idx * 95);
      });
    }

    startMusic(eraId) {
      this.currentEra = eraId || 'dino';
      if (!this.musicEnabled) return;
      this.stopMusic();
      const melodies = {
        dino: [262, 330, 392, 330, 294, 349, 440, 392],
        egypt: [294, 349, 415, 440, 415, 349, 330, 294],
        medieval: [262, 294, 392, 440, 392, 330, 294, 262],
        future: [330, 440, 494, 659, 587, 494, 440, 392],
        space: [247, 370, 440, 587, 494, 440, 370, 330],
      };
      const notes = melodies[this.currentEra] || melodies.dino;
      this.musicStep = 0;

      this.musicTimer = setInterval(() => {
        if (!this.musicEnabled) return;
        try {
          this.ensureContext();
          if (!this.ctx || this.ctx.state !== 'running') return;
          const freq = notes[this.musicStep % notes.length];
          this.musicStep++;
          const now = this.ctx.currentTime;
          const osc = this.ctx.createOscillator();
          const gain = this.ctx.createGain();
          osc.type = 'sine';
          osc.frequency.setValueAtTime(freq, now);
          gain.gain.setValueAtTime(0.032, now);
          gain.gain.exponentialRampToValueAtTime(0.001, now + 0.34);
          osc.connect(gain);
          gain.connect(this.ctx.destination);
          osc.start(now);
          osc.stop(now + 0.36);
        } catch (_) {}
      }, 420);
    }

    stopMusic() {
      if (this.musicTimer) {
        clearInterval(this.musicTimer);
        this.musicTimer = null;
      }
    }
  }

  window.TimehopAudio = new SoundEngine();
})();
