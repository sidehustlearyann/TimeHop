(function () {
  class GameEngine {
    constructor(canvas, callbacks) {
      this.canvas = canvas;
      this.ctx = canvas.getContext('2d');
      this.callbacks = callbacks;
      this.rafId = null;
      this.lastTs = 0;
      this.paused = false;
      this.running = false;

      this.input = {
        left: false,
        right: false,
        jumpPressed: false,
        jumpBuffer: 0,
      };

      this.state = null;
    }

    startWorld(world, charDef) {
      this.stop();
      this.state = {
        world,
        charDef,
        time: 0,
        camX: 0,
        hearts: 3,
        coins: 0,
        crystals: 0,
        specialCount: 0,
        puzzleSolved: false,
        reachedPortal: false,
        npcsMetIds: new Set(),
        jumpsMade: 0,
        respawn: { x: 70, y: 310 },
        player: {
          x: 70,
          y: 310,
          w: 34,
          h: 48,
          vx: 0,
          vy: 0,
          facing: 1,
          onGround: false,
          coyoteTimer: 0,
          invulnTimer: 0,
        },
        coinsList: world.coins.map((c) => ({ ...c, collected: false })),
        specials: world.specials.map((s) => ({ ...s, collected: false })),
        crystalsList: world.crystals.map((c) => ({ ...c, collected: false })),
        checkpoints: world.checkpoints.map((cp) => ({ ...cp, active: false })),
        enemies: world.enemies.map((e) => ({ ...e, dir: 1, alive: true })),
        particles: [],
      };
      // Alias names expected by renderer
      this.state.coins = this.state.coinsList;
      this.state.crystals = this.state.crystalsList;
      this.state.collectedCoins = 0;
      this.state.collectedCrystals = 0;

      this.paused = false;
      this.running = true;
      this.lastTs = performance.now();
      this.callbacks.onHudUpdate(this.getHudSnapshot());
      window.TimehopAudio.startMusic(world.id);

      const loop = (ts) => {
        if (!this.running) return;
        const dt = Math.min(0.035, Math.max(0.001, (ts - this.lastTs) / 1000));
        this.lastTs = ts;
        if (!this.paused) {
          this.update(dt);
        }
        this.render();
        this.rafId = requestAnimationFrame(loop);
      };
      this.rafId = requestAnimationFrame(loop);
    }

    stop() {
      this.running = false;
      if (this.rafId) {
        cancelAnimationFrame(this.rafId);
        this.rafId = null;
      }
      window.TimehopAudio.stopMusic();
    }

    setPaused(paused) {
      this.paused = paused;
    }

    triggerJump() {
      this.input.jumpBuffer = 0.14;
    }

    spawnParticles(x, y, color, count = 8) {
      if (!this.state) return;
      for (let i = 0; i < count; i++) {
        const ang = (Math.PI * 2 * i) / count + Math.random() * 0.4;
        const spd = 60 + Math.random() * 120;
        this.state.particles.push({
          x,
          y,
          vx: Math.cos(ang) * spd,
          vy: Math.sin(ang) * spd - 40,
          size: 3 + Math.random() * 3,
          color,
          life: 0.45,
          maxLife: 0.45,
        });
      }
    }

    getSolidRects() {
      const s = this.state;
      const rects = [];
      s.world.groundSegments.forEach((g) => rects.push({ x: g.x, y: 370, w: g.w, h: 120 }));
      s.world.platforms.forEach((p) => rects.push(p));
      if (s.world.puzzleBridge && s.puzzleSolved) {
        rects.push(s.world.puzzleBridge);
      }
      if (s.world.puzzleDoor && !s.puzzleSolved) {
        rects.push(s.world.puzzleDoor);
      }
      return rects;
    }

    overlap(a, b) {
      return a.x < b.x + b.w && a.x + a.w > b.x && a.y < b.y + b.h && a.y + a.h > b.y;
    }

    update(dt) {
      const s = this.state;
      const pl = s.player;
      s.time += dt;

      if (pl.invulnTimer > 0) pl.invulnTimer -= dt;
      if (this.input.jumpBuffer > 0) this.input.jumpBuffer -= dt;

      // Horizontal movement
      const moveSpeed = 290;
      if (this.input.left && !this.input.right) {
        pl.vx = -moveSpeed;
        pl.facing = -1;
      } else if (this.input.right && !this.input.left) {
        pl.vx = moveSpeed;
        pl.facing = 1;
      } else {
        pl.vx *= 0.72;
        if (Math.abs(pl.vx) < 8) pl.vx = 0;
      }

      // Coyote & Jump Buffer
      if (pl.onGround) {
        pl.coyoteTimer = 0.12;
      } else if (pl.coyoteTimer > 0) {
        pl.coyoteTimer -= dt;
      }

      if (this.input.jumpBuffer > 0 && pl.coyoteTimer > 0) {
        pl.vy = -590;
        pl.onGround = false;
        pl.coyoteTimer = 0;
        this.input.jumpBuffer = 0;
        s.jumpsMade += 1;
        this.spawnParticles(pl.x + pl.w / 2, pl.y + pl.h, '#ffffff', 5);
        window.TimehopAudio.playJump();
      }

      // Gravity
      pl.vy = Math.min(820, pl.vy + s.world.gravity * dt);

      const solids = this.getSolidRects();

      // Move X & resolve
      pl.x += pl.vx * dt;
      pl.x = Math.max(0, Math.min(s.world.width - pl.w, pl.x));
      for (const r of solids) {
        if (this.overlap(pl, r)) {
          if (pl.vx > 0) pl.x = r.x - pl.w;
          else if (pl.vx < 0) pl.x = r.x + r.w;
          pl.vx = 0;
        }
      }

      // Move Y & resolve
      const prevBottom = pl.y + pl.h;
      pl.y += pl.vy * dt;
      pl.onGround = false;
      for (const r of solids) {
        if (this.overlap(pl, r)) {
          if (pl.vy >= 0 && prevBottom <= r.y + 18) {
            pl.y = r.y - pl.h;
            pl.vy = 0;
            pl.onGround = true;
          } else if (pl.vy < 0 && pl.y >= r.y + r.h - 16) {
            pl.y = r.y + r.h;
            pl.vy = 0;
          }
        }
      }

      // Pit fall check
      if (pl.y > 490) {
        this.damagePlayer(true);
      }

      // Checkpoints
      s.checkpoints.forEach((cp) => {
        if (!cp.active && Math.abs(pl.x + pl.w / 2 - cp.x) < 34 && Math.abs(pl.y + pl.h - cp.y) < 60) {
          cp.active = true;
          s.respawn = { x: cp.x - 16, y: cp.y - 54 };
          this.spawnParticles(cp.x, cp.y - 40, '#6bcb3d', 10);
          window.TimehopAudio.playCheckpoint();
          this.callbacks.onToast('Checkpoint Reached! 🚩');
        }
      });

      // Coins
      s.coinsList.forEach((c) => {
        if (!c.collected && Math.hypot(pl.x + pl.w / 2 - c.x, pl.y + pl.h / 2 - c.y) < 30) {
          c.collected = true;
          s.collectedCoins += 1;
          this.spawnParticles(c.x, c.y, '#ffca3a', 7);
          window.TimehopAudio.playCoin();
          this.callbacks.onHudUpdate(this.getHudSnapshot());
        }
      });

      // Special items
      s.specials.forEach((sp) => {
        if (!sp.collected && Math.hypot(pl.x + pl.w / 2 - sp.x, pl.y + pl.h / 2 - sp.y) < 32) {
          sp.collected = true;
          s.specialCount += 1;
          this.spawnParticles(sp.x, sp.y, '#ff595e', 10);
          window.TimehopAudio.playEgg();
          this.callbacks.onToast(`Collected ${s.world.specialIcon} (${s.specialCount}/${s.world.specials.length})!`);
          this.callbacks.onHudUpdate(this.getHudSnapshot());
        }
      });

      // Time Crystals
      s.crystalsList.forEach((cr) => {
        if (!cr.collected && Math.hypot(pl.x + pl.w / 2 - cr.x, pl.y + pl.h / 2 - cr.y) < 32) {
          cr.collected = true;
          s.collectedCrystals += 1;
          this.spawnParticles(cr.x, cr.y, '#4cc9f0', 12);
          window.TimehopAudio.playCrystal();
          this.callbacks.onToast('Time Crystal Found! 💎');
          this.callbacks.onHudUpdate(this.getHudSnapshot());
        }
      });

      // Hazards
      if (pl.invulnTimer <= 0) {
        for (const hz of s.world.hazards) {
          if (this.overlap(pl, hz)) {
            this.damagePlayer(false);
            break;
          }
        }
      }

      // Enemies
      s.enemies.forEach((en) => {
        if (!en.alive) return;
        en.x += en.dir * en.speed * dt;
        if (en.x < en.minX) {
          en.x = en.minX;
          en.dir = 1;
        } else if (en.x > en.maxX) {
          en.x = en.maxX;
          en.dir = -1;
        }

        const er = { x: en.x - 15, y: en.y - 26, w: 30, h: 26 };
        if (this.overlap(pl, er)) {
          if (pl.vy > 0 && pl.y + pl.h - pl.vy * dt <= er.y + 12) {
            en.alive = false;
            pl.vy = -420;
            this.spawnParticles(en.x, en.y - 14, '#ffca3a', 12);
            window.TimehopAudio.playStomp();
          } else if (pl.invulnTimer <= 0) {
            this.damagePlayer(false);
          }
        }
      });

      // Particles
      s.particles = s.particles.filter((pt) => {
        pt.x += pt.vx * dt;
        pt.y += pt.vy * dt;
        pt.vy += 320 * dt;
        pt.life -= dt;
        return pt.life > 0;
      });

      // Portal touch auto-complete
      const pt = s.world.portal;
      if (!s.reachedPortal && Math.hypot(pl.x + pl.w / 2 - pt.x, pl.y + pl.h / 2 - (pt.y - 44)) < 42) {
        this.finishWorld();
        return;
      }

      // Camera smooth follow
      const dpr = window.devicePixelRatio || 1;
      const vw = this.canvas.width / dpr;
      const vh = this.canvas.height / dpr;
      const vp = window.TimehopRenderer.computeViewport(vw, vh);
      const targetCam = Math.max(0, Math.min(s.world.width - vp.logicalW, pl.x + pl.w / 2 - vp.logicalW * 0.36));
      s.camX += (targetCam - s.camX) * Math.min(1, dt * 8);

      // Interact prompt
      const nearby = this.getNearbyInteractable();
      this.callbacks.onInteractHint(nearby ? nearby.label : null);
    }

    damagePlayer(fellInPit) {
      const s = this.state;
      const pl = s.player;
      window.TimehopAudio.playHurt();
      s.hearts -= 1;
      this.spawnParticles(pl.x + pl.w / 2, pl.y + pl.h / 2, '#ff595e', 10);

      if (fellInPit || s.hearts <= 0) {
        if (s.hearts <= 0) {
          s.hearts = 3;
          this.callbacks.onToast('Back to Checkpoint! ❤️❤️❤️');
        }
        pl.x = s.respawn.x;
        pl.y = s.respawn.y;
        pl.vx = 0;
        pl.vy = 0;
      } else {
        pl.vy = -340;
      }
      pl.invulnTimer = 1.3;
      this.callbacks.onHudUpdate(this.getHudSnapshot());
    }

    getNearbyInteractable() {
      const s = this.state;
      if (!s) return null;
      const cx = s.player.x + s.player.w / 2;
      const cy = s.player.y + s.player.h / 2;

      for (const npc of s.world.npcs) {
        if (Math.hypot(cx - npc.x, cy - (npc.y - 24)) < 68) {
          return { kind: 'npc', data: npc, label: `Talk to ${npc.name}` };
        }
      }
      const pc = s.world.puzzleConsole;
      if (pc && !s.puzzleSolved && Math.hypot(cx - pc.x, cy - (pc.y + 24)) < 68) {
        return { kind: 'puzzle', data: pc, label: `Open ${pc.title}` };
      }
      const pt = s.world.portal;
      if (Math.hypot(cx - pt.x, cy - (pt.y - 44)) < 70) {
        return { kind: 'portal', data: pt, label: 'Enter Time Portal!' };
      }
      return null;
    }

    interact() {
      const target = this.getNearbyInteractable();
      if (!target) return;
      if (target.kind === 'npc') {
        this.state.npcsMetIds.add(target.data.id);
        this.paused = true;
        window.TimehopAudio.playClick();
        this.callbacks.onOpenDialogue(target.data);
      } else if (target.kind === 'puzzle') {
        this.paused = true;
        window.TimehopAudio.playClick();
        this.callbacks.onOpenPuzzle(target.data);
      } else if (target.kind === 'portal') {
        this.finishWorld();
      }
    }

    markPuzzleSolved() {
      if (!this.state) return;
      this.state.puzzleSolved = true;
      const pc = this.state.world.puzzleConsole;
      if (pc) {
        this.spawnParticles(pc.x, pc.y + 20, '#6bcb3d', 16);
      }
      this.callbacks.onToast('Puzzle Solved! Path Opened! 🎉');
      this.callbacks.onHudUpdate(this.getHudSnapshot());
    }

    finishWorld() {
      const s = this.state;
      if (!s || s.reachedPortal) return;
      s.reachedPortal = true;
      this.paused = true;
      window.TimehopAudio.playWinFanfare();
      this.callbacks.onHudUpdate(this.getHudSnapshot());
      this.callbacks.onWorldComplete(this.getHudSnapshot());
    }

    getHudSnapshot() {
      const s = this.state;
      if (!s) return null;
      const specialDone = s.specialCount >= s.world.specials.length;
      const puzzleDone = s.puzzleSolved;
      const portalDone = s.reachedPortal;
      const missions = [
        { text: s.world.missions[0].text, done: specialDone },
        { text: s.world.missions[1].text, done: puzzleDone },
        { text: s.world.missions[2].text, done: portalDone },
      ];
      const missionsDone = missions.filter((m) => m.done).length;
      return {
        world: s.world,
        hearts: s.hearts,
        coins: s.collectedCoins,
        crystals: s.collectedCrystals,
        specialCount: s.specialCount,
        specialTarget: s.world.specials.length,
        puzzleSolved: s.puzzleSolved,
        npcsMet: s.npcsMetIds.size,
        jumpsMade: s.jumpsMade,
        missions,
        missionsDone,
      };
    }

    render() {
      if (!this.state) return;
      const dpr = window.devicePixelRatio || 1;
      const vw = this.canvas.width / dpr;
      const vh = this.canvas.height / dpr;
      this.ctx.save();
      this.ctx.scale(dpr, dpr);
      window.TimehopRenderer.drawWorldScene(this.ctx, this.state, vw, vh);
      this.ctx.restore();
    }
  }

  window.TimehopGameEngine = GameEngine;
})();
