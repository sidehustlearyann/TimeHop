(function () {
  const storage = window.TimehopStorage;
  const audio = window.TimehopAudio;

  let activeWorldId = 'dino';
  let ui = null;
  let engine = null;

  function resizeGameCanvas() {
    const canvas = document.getElementById('game-canvas');
    const dpr = window.devicePixelRatio || 1;
    canvas.width = Math.max(320, Math.floor(window.innerWidth * dpr));
    canvas.height = Math.max(240, Math.floor(window.innerHeight * dpr));
  }

  function startWorld(worldId) {
    const world = window.TIMEHOP_WORLDS.find((w) => w.id === worldId) || window.TIMEHOP_WORLDS[0];
    const charDef =
      window.TIMEHOP_CHARACTERS.find((c) => c.id === storage.data.selectedCharacter) ||
      window.TIMEHOP_CHARACTERS[0];
    activeWorldId = world.id;

    ui.showScreen('game');
    ui.applyTouchVisibility();
    resizeGameCanvas();
    document.getElementById('hud-missions-drawer').classList.add('hidden');
    engine.startWorld(world, charDef);
  }

  function closeAllModals() {
    ['modal-pause', 'modal-dialogue', 'modal-puzzle', 'modal-complete'].forEach((id) => {
      document.getElementById(id).classList.add('hidden');
    });
  }

  function initMenuPreview() {
    const cvs = document.getElementById('menu-preview-canvas');
    const ctx = cvs.getContext('2d');
    let t = 0;
    function tick() {
      if (ui && ui.currentScreen === 'menu') {
        t += 0.03;
        ctx.clearRect(0, 0, cvs.width, cvs.height);
        ctx.fillStyle = '#6bcb3d';
        ctx.fillRect(0, 112, cvs.width, 28);
        const ch =
          window.TIMEHOP_CHARACTERS.find((c) => c.id === storage.data.selectedCharacter) ||
          window.TIMEHOP_CHARACTERS[0];
        window.TimehopRenderer.drawHeroSprite(ctx, ch, 92, 64, 34, 48, 1, t, true, true);
      }
      requestAnimationFrame(tick);
    }
    requestAnimationFrame(tick);
  }

  function bindTouchControl(btnId, onDown, onUp) {
    const el = document.getElementById(btnId);
    const down = (e) => {
      e.preventDefault();
      el.classList.add('pressed');
      audio.ensureContext();
      onDown();
    };
    const up = (e) => {
      e.preventDefault();
      el.classList.remove('pressed');
      if (onUp) onUp();
    };
    el.addEventListener('pointerdown', down);
    el.addEventListener('pointerup', up);
    el.addEventListener('pointercancel', up);
    el.addEventListener('pointerleave', up);
  }

  function bootstrap() {
    audio.setConfig(storage.data.settings.sfx, storage.data.settings.music);
    ui = new window.TimehopUI(startWorld);

    const canvas = document.getElementById('game-canvas');
    engine = new window.TimehopGameEngine(canvas, {
      onHudUpdate: (snap) => ui.updateHud(snap),
      onToast: (msg) => ui.showToast(msg),
      onInteractHint: (label) => {
        const hint = document.getElementById('interact-hint');
        if (label) {
          hint.innerHTML = `<strong>${label}</strong> — Tap ★ or Press E`;
          hint.classList.remove('hidden');
        } else {
          hint.classList.add('hidden');
        }
      },
      onOpenDialogue: (npc) => {
        document.getElementById('dialogue-avatar').textContent = npc.avatar;
        document.getElementById('dialogue-speaker').textContent = npc.name;
        document.getElementById('dialogue-text').textContent = npc.line;
        document.getElementById('modal-dialogue').classList.remove('hidden');
      },
      onOpenPuzzle: (puzzle) => {
        ui.openPuzzleModal(puzzle, () => {
          engine.markPuzzleSolved();
          engine.setPaused(false);
        });
      },
      onWorldComplete: (snap) => {
        storage.recordRunStats({ jumps: snap.jumpsMade, coins: 0 });
        const nextWorld = window.TIMEHOP_WORLDS[snap.world.index + 1] || null;
        const stars = snap.missionsDone >= 3 ? 3 : snap.missionsDone >= 2 ? 2 : 1;
        const coinsEarned = snap.coins + stars * 10;

        const { newlyUnlocked } = storage.completeWorld(
          snap.world.id,
          nextWorld ? nextWorld.id : null,
          {
            stars,
            coinsEarned,
            crystalsEarned: snap.crystals,
            missionsDone: snap.missionsDone,
            puzzleSolved: snap.puzzleSolved,
            npcsMet: snap.npcsMet,
          }
        );

        document.getElementById('complete-title').textContent = `${snap.world.name} Complete!`;
        document.getElementById('complete-subtitle').textContent =
          nextWorld ? 'Your Time Machine is charged for the next era!' : 'You conquered ALL 5 eras of TIMEHOP!';
        document.getElementById('complete-stars').textContent = '⭐'.repeat(stars) + '☆'.repeat(3 - stars);
        document.getElementById('complete-coins').textContent = coinsEarned;
        document.getElementById('complete-crystals').textContent = snap.crystals;

        const mList = document.getElementById('complete-missions-list');
        mList.innerHTML = '';
        snap.missions.forEach((m) => {
          const li = document.createElement('li');
          li.textContent = `${m.done ? '✅' : '⬜'} ${m.text}`;
          mList.appendChild(li);
        });

        const banner = document.getElementById('complete-unlock-banner');
        if (newlyUnlocked && nextWorld) {
          banner.textContent = `🎉 Unlocked New Era: ${nextWorld.name}!`;
          banner.classList.remove('hidden');
        } else {
          banner.classList.add('hidden');
        }

        const nextBtn = document.getElementById('btn-complete-next');
        nextBtn.classList.toggle('hidden', !nextWorld);
        nextBtn.onclick = () => {
          closeAllModals();
          if (nextWorld) startWorld(nextWorld.id);
        };

        document.getElementById('modal-complete').classList.remove('hidden');
      },
    });

    // Loading animation -> Main Menu
    let prog = 0;
    const fill = document.getElementById('loading-bar-fill');
    const loadTimer = setInterval(() => {
      prog += 18;
      fill.style.width = `${Math.min(100, prog)}%`;
      if (prog >= 100) {
        clearInterval(loadTimer);
        ui.showScreen('menu');
      }
    }, 120);

    // Main Menu Buttons
    document.getElementById('btn-menu-play').onclick = () => {
      audio.ensureContext();
      audio.playClick();
      const highestIdx = Math.min(
        window.TIMEHOP_WORLDS.length - 1,
        storage.data.unlockedWorlds.length - 1
      );
      startWorld(window.TIMEHOP_WORLDS[Math.max(0, highestIdx)].id);
    };
    document.getElementById('btn-menu-worlds').onclick = () => { audio.playClick(); ui.showScreen('worlds'); };
    document.getElementById('btn-menu-characters').onclick = () => { audio.playClick(); ui.showScreen('characters'); };
    document.getElementById('btn-menu-rewards').onclick = () => { audio.playClick(); ui.showScreen('rewards'); };
    document.getElementById('btn-menu-settings').onclick = () => { audio.playClick(); ui.showScreen('settings'); };
    document.getElementById('btn-menu-about').onclick = () => { audio.playClick(); ui.showScreen('about'); };

    // Back Buttons
    document.getElementById('btn-char-back').onclick = () => { audio.playClick(); ui.showScreen('menu'); };
    document.getElementById('btn-worlds-back').onclick = () => { audio.playClick(); ui.showScreen('menu'); };
    document.getElementById('btn-rewards-back').onclick = () => { audio.playClick(); ui.showScreen('menu'); };
    document.getElementById('btn-settings-back').onclick = () => { audio.playClick(); ui.showScreen('menu'); };
    document.getElementById('btn-about-back').onclick = () => { audio.playClick(); ui.showScreen('menu'); };

    // Rewards Tabs
    document.getElementById('tab-daily').onclick = (e) => {
      audio.playClick();
      ui.activeTab = 'daily';
      e.target.classList.add('active');
      document.getElementById('tab-achievements').classList.remove('active');
      ui.renderRewards();
    };
    document.getElementById('tab-achievements').onclick = (e) => {
      audio.playClick();
      ui.activeTab = 'achievements';
      e.target.classList.add('active');
      document.getElementById('tab-daily').classList.remove('active');
      ui.renderRewards();
    };

    // Settings Controls
    document.getElementById('set-sfx').onchange = (e) => {
      storage.data.settings.sfx = e.target.checked;
      storage.save();
      audio.setConfig(storage.data.settings.sfx, storage.data.settings.music);
    };
    document.getElementById('set-music').onchange = (e) => {
      storage.data.settings.music = e.target.checked;
      storage.save();
      audio.setConfig(storage.data.settings.sfx, storage.data.settings.music);
    };
    document.getElementById('set-touch').onchange = (e) => {
      storage.data.settings.touchControls = e.target.value;
      storage.save();
      ui.applyTouchVisibility();
    };
    document.getElementById('set-unlock-all').onchange = (e) => {
      storage.data.settings.unlockAllWorlds = e.target.checked;
      storage.save();
    };
    document.getElementById('btn-reset-save').onclick = () => {
      storage.reset();
      audio.setConfig(storage.data.settings.sfx, storage.data.settings.music);
      ui.refreshSettings();
      ui.refreshMenu();
      audio.playClick();
    };

    // Gameplay HUD & Modals
    document.getElementById('btn-missions-toggle').onclick = () => {
      audio.playClick();
      document.getElementById('hud-missions-drawer').classList.toggle('hidden');
    };
    document.getElementById('btn-game-pause').onclick = () => {
      audio.playClick();
      engine.setPaused(true);
      document.getElementById('modal-pause').classList.remove('hidden');
    };
    document.getElementById('btn-pause-resume').onclick = () => {
      audio.playClick();
      closeAllModals();
      engine.setPaused(false);
    };
    document.getElementById('btn-pause-restart').onclick = () => {
      audio.playClick();
      closeAllModals();
      startWorld(activeWorldId);
    };
    document.getElementById('btn-pause-worlds').onclick = () => {
      audio.playClick();
      closeAllModals();
      engine.stop();
      ui.showScreen('worlds');
    };
    document.getElementById('btn-pause-menu').onclick = () => {
      audio.playClick();
      closeAllModals();
      engine.stop();
      ui.showScreen('menu');
    };
    document.getElementById('btn-dialogue-close').onclick = () => {
      audio.playClick();
      document.getElementById('modal-dialogue').classList.add('hidden');
      engine.setPaused(false);
    };
    document.getElementById('btn-puzzle-close').onclick = () => {
      audio.playClick();
      document.getElementById('modal-puzzle').classList.add('hidden');
      engine.setPaused(false);
    };
    document.getElementById('btn-complete-replay').onclick = () => {
      audio.playClick();
      closeAllModals();
      startWorld(activeWorldId);
    };
    document.getElementById('btn-complete-worlds').onclick = () => {
      audio.playClick();
      closeAllModals();
      engine.stop();
      ui.showScreen('worlds');
    };

    // Mobile Touch Controls
    bindTouchControl('ctrl-left', () => { engine.input.left = true; }, () => { engine.input.left = false; });
    bindTouchControl('ctrl-right', () => { engine.input.right = true; }, () => { engine.input.right = false; });
    bindTouchControl('ctrl-jump', () => { engine.triggerJump(); });
    bindTouchControl('ctrl-action', () => { engine.interact(); });

    // Desktop Keyboard Controls
    window.addEventListener('keydown', (e) => {
      if (ui.currentScreen !== 'game') return;
      audio.ensureContext();
      if (e.code === 'ArrowLeft' || e.code === 'KeyA') engine.input.left = true;
      if (e.code === 'ArrowRight' || e.code === 'KeyD') engine.input.right = true;
      if (e.code === 'Space' || e.code === 'ArrowUp' || e.code === 'KeyW') {
        e.preventDefault();
        engine.triggerJump();
      }
      if (e.code === 'KeyE' || e.code === 'Enter') engine.interact();
      if (e.code === 'Escape' || e.code === 'KeyP') {
        const pauseModal = document.getElementById('modal-pause');
        if (pauseModal.classList.contains('hidden')) {
          engine.setPaused(true);
          pauseModal.classList.remove('hidden');
        } else {
          pauseModal.classList.add('hidden');
          engine.setPaused(false);
        }
      }
    });

    window.addEventListener('keyup', (e) => {
      if (!engine) return;
      if (e.code === 'ArrowLeft' || e.code === 'KeyA') engine.input.left = false;
      if (e.code === 'ArrowRight' || e.code === 'KeyD') engine.input.right = false;
    });

    window.addEventListener('resize', () => {
      if (ui.currentScreen === 'game') {
        resizeGameCanvas();
        ui.applyTouchVisibility();
      }
    });

    // Android Back Button Hook
    window.handleAndroidBack = () => {
      const openModal = ['modal-puzzle', 'modal-dialogue', 'modal-pause'].find(
        (id) => !document.getElementById(id).classList.contains('hidden')
      );
      if (openModal) {
        document.getElementById(openModal).classList.add('hidden');
        engine.setPaused(false);
        return true;
      }
      if (!document.getElementById('modal-complete').classList.contains('hidden')) {
        closeAllModals();
        engine.stop();
        ui.showScreen('worlds');
        return true;
      }
      if (ui.currentScreen === 'game') {
        engine.setPaused(true);
        document.getElementById('modal-pause').classList.remove('hidden');
        return true;
      }
      if (['characters', 'worlds', 'rewards', 'settings', 'about'].includes(ui.currentScreen)) {
        ui.showScreen('menu');
        return true;
      }
      return false;
    };

    initMenuPreview();
  }

  document.addEventListener('DOMContentLoaded', bootstrap);
})();
