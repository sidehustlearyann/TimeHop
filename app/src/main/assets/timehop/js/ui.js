(function () {
  class UIController {
    constructor(onStartWorld) {
      this.onStartWorld = onStartWorld;
      this.currentScreen = 'loading';
      this.activeTab = 'daily';
      this.toastTimer = null;
    }

    showScreen(screenId) {
      this.currentScreen = screenId;
      document.querySelectorAll('.screen').forEach((el) => el.classList.remove('active'));
      const target = document.getElementById(`screen-${screenId}`);
      if (target) target.classList.add('active');

      if (screenId === 'menu') this.refreshMenu();
      if (screenId === 'characters') this.renderCharacters();
      if (screenId === 'worlds') this.renderWorlds();
      if (screenId === 'rewards') this.renderRewards();
      if (screenId === 'settings') this.refreshSettings();
    }

    refreshMenu() {
      const store = window.TimehopStorage;
      document.getElementById('menu-coins').textContent = store.data.coins;
      document.getElementById('menu-crystals').textContent = store.data.crystals;
      document.getElementById('menu-stars').textContent = store.getTotalStars();
    }

    renderCharacters() {
      const store = window.TimehopStorage;
      document.getElementById('char-coins').textContent = store.data.coins;
      const grid = document.getElementById('character-grid');
      grid.innerHTML = '';

      window.TIMEHOP_CHARACTERS.forEach((ch) => {
        const unlocked = store.data.unlockedCharacters.includes(ch.id);
        const selected = store.data.selectedCharacter === ch.id;
        const card = document.createElement('div');
        card.className = `char-card ${selected ? 'selected' : ''}`;

        const cvs = document.createElement('canvas');
        cvs.width = 110;
        cvs.height = 95;
        const cctx = cvs.getContext('2d');
        window.TimehopRenderer.drawHeroSprite(cctx, ch, 38, 30, 34, 48, 1, 0, false, true);

        const title = document.createElement('strong');
        title.textContent = ch.name;
        const desc = document.createElement('span');
        desc.style.fontSize = '12px';
        desc.textContent = ch.desc;

        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = `btn btn-wide ${selected ? 'btn-teal' : unlocked ? 'btn-blue' : 'btn-gold'}`;
        if (selected) {
          btn.textContent = '✓ Selected';
        } else if (unlocked) {
          btn.textContent = 'Choose Hero';
          btn.onclick = () => {
            window.TimehopAudio.playClick();
            store.data.selectedCharacter = ch.id;
            store.save();
            this.renderCharacters();
          };
        } else {
          btn.textContent = `🔓 Unlock (🪙 ${ch.costCoins})`;
          btn.onclick = () => {
            if (store.data.coins >= ch.costCoins) {
              store.data.coins -= ch.costCoins;
              store.data.unlockedCharacters.push(ch.id);
              store.data.selectedCharacter = ch.id;
              store.save();
              window.TimehopAudio.playPuzzleWin();
              this.renderCharacters();
            } else {
              window.TimehopAudio.playHurt();
              btn.textContent = `Need 🪙 ${ch.costCoins}!`;
            }
          };
        }

        card.append(cvs, title, desc, btn);
        grid.appendChild(card);
      });
    }

    renderWorlds() {
      const store = window.TimehopStorage;
      document.getElementById('worlds-crystals').textContent = store.data.crystals;
      const list = document.getElementById('worlds-grid');
      list.innerHTML = '';

      window.TIMEHOP_WORLDS.forEach((world, idx) => {
        const unlocked = store.isWorldUnlocked(world.id, idx);
        const prog = store.data.worldProgress[world.id] || { stars: 0, crystals: 0, missionsDone: 0, completed: false };

        const card = document.createElement('div');
        card.className = `world-card ${unlocked ? '' : 'locked'}`;
        card.style.borderLeft = `10px solid ${world.palette.groundTop}`;

        const info = document.createElement('div');
        info.className = 'world-info';
        info.innerHTML = `
          <h3>${world.badge} — ${world.name}</h3>
          <p>${world.subtitle}</p>
          <div class="world-meta">
            <span>⭐ ${prog.stars}/3</span>
            <span>💎 ${prog.crystals}/3</span>
            <span>🎯 ${prog.missionsDone}/3 Missions</span>
          </div>
        `;

        const actions = document.createElement('div');
        if (unlocked) {
          const playBtn = document.createElement('button');
          playBtn.type = 'button';
          playBtn.className = 'btn btn-primary';
          playBtn.textContent = prog.completed ? '▶ Replay' : '▶ Play';
          playBtn.onclick = () => {
            window.TimehopAudio.playClick();
            this.onStartWorld(world.id);
          };
          actions.appendChild(playBtn);
        } else {
          const unlockBtn = document.createElement('button');
          unlockBtn.type = 'button';
          unlockBtn.className = 'btn btn-gold';
          unlockBtn.textContent = `🔒 Beat Prev or 🪙 ${world.unlockCostCoins}`;
          unlockBtn.onclick = () => {
            if (store.unlockWorldWithCoins(world.id, world.unlockCostCoins)) {
              window.TimehopAudio.playPuzzleWin();
              this.renderWorlds();
            } else {
              window.TimehopAudio.playHurt();
              unlockBtn.textContent = `Need 🪙 ${world.unlockCostCoins}!`;
            }
          };
          actions.appendChild(unlockBtn);
        }

        card.append(info, actions);
        list.appendChild(card);
      });
    }

    renderRewards() {
      const store = window.TimehopStorage;
      document.getElementById('rewards-coins').textContent = store.data.coins;
      const container = document.getElementById('rewards-content');
      container.innerHTML = '';

      if (this.activeTab === 'daily') {
        const dailies = store.getDailyChallenges();
        dailies.forEach((d) => {
          const done = d.current >= d.target;
          const claimed = store.data.daily.claimed.includes(d.id);
          const pct = Math.min(100, Math.round((d.current / d.target) * 100));

          const card = document.createElement('div');
          card.className = 'reward-card';
          const left = document.createElement('div');
          left.style.flex = '1';
          left.innerHTML = `
            <strong>${d.title}</strong>
            <div style="font-size:13px;color:#555">${d.desc} (${Math.min(d.current, d.target)}/${d.target})</div>
            <div class="progress-track"><div class="progress-fill" style="width:${pct}%"></div></div>
          `;

          const btn = document.createElement('button');
          btn.type = 'button';
          btn.className = `btn ${claimed ? 'btn-outline' : done ? 'btn-gold' : 'btn-outline'}`;
          btn.disabled = !done || claimed;
          btn.textContent = claimed ? '✓ Claimed' : done ? `Claim 🪙${d.rewardCoins}` : `🪙${d.rewardCoins}`;
          btn.onclick = () => {
            if (store.claimDaily(d.id, d.rewardCoins)) {
              window.TimehopAudio.playCoin();
              this.renderRewards();
            }
          };

          card.append(left, btn);
          container.appendChild(card);
        });
      } else {
        window.TIMEHOP_ACHIEVEMENTS.forEach((a) => {
          const val = store.data.stats[a.stat] || 0;
          const done = val >= a.target;
          const claimed = store.data.claimedAchievements.includes(a.id);
          const pct = Math.min(100, Math.round((val / a.target) * 100));

          const card = document.createElement('div');
          card.className = 'reward-card';
          const left = document.createElement('div');
          left.style.flex = '1';
          left.innerHTML = `
            <strong>${a.title}</strong>
            <div style="font-size:13px;color:#555">${a.desc} (${Math.min(val, a.target)}/${a.target})</div>
            <div class="progress-track"><div class="progress-fill" style="width:${pct}%"></div></div>
          `;

          const btn = document.createElement('button');
          btn.type = 'button';
          btn.className = `btn ${claimed ? 'btn-outline' : done ? 'btn-gold' : 'btn-outline'}`;
          btn.disabled = !done || claimed;
          btn.textContent = claimed ? '✓ Claimed' : done ? `Claim 🪙${a.rewardCoins}` : `🪙${a.rewardCoins}`;
          btn.onclick = () => {
            if (store.claimAchievement(a.id, a.rewardCoins)) {
              window.TimehopAudio.playWinFanfare();
              this.renderRewards();
            }
          };

          card.append(left, btn);
          container.appendChild(card);
        });
      }
    }

    refreshSettings() {
      const cfg = window.TimehopStorage.data.settings;
      document.getElementById('set-sfx').checked = cfg.sfx;
      document.getElementById('set-music').checked = cfg.music;
      document.getElementById('set-touch').value = cfg.touchControls;
      document.getElementById('set-unlock-all').checked = cfg.unlockAllWorlds;
    }

    applyTouchVisibility() {
      const mode = window.TimehopStorage.data.settings.touchControls;
      const el = document.getElementById('touch-controls');
      const isTouch = 'ontouchstart' in window || navigator.maxTouchPoints > 0 || window.innerWidth <= 900;
      const show = mode === 'on' || (mode === 'auto' && isTouch);
      el.classList.toggle('hidden', !show);
    }

    updateHud(snap) {
      if (!snap) return;
      document.getElementById('hud-world-name').textContent = snap.world.name;
      document.getElementById('hud-hearts').textContent = '❤️'.repeat(Math.max(0, snap.hearts)) || '💔';
      document.getElementById('hud-coins').textContent = snap.coins;
      document.getElementById('hud-crystals').textContent = `${snap.crystals}/3`;
      document.getElementById('hud-special-icon').textContent = snap.world.specialIcon;
      document.getElementById('hud-special').textContent = `${snap.specialCount}/${snap.specialTarget}`;
      document.getElementById('hud-missions-count').textContent = `${snap.missionsDone}/3`;

      const list = document.getElementById('hud-missions-list');
      list.innerHTML = '';
      snap.missions.forEach((m) => {
        const li = document.createElement('li');
        li.textContent = `${m.done ? '✅' : '⬜'} ${m.text}`;
        list.appendChild(li);
      });
    }

    showToast(msg) {
      const el = document.getElementById('game-toast');
      el.textContent = msg;
      el.classList.remove('hidden');
      if (this.toastTimer) clearTimeout(this.toastTimer);
      this.toastTimer = setTimeout(() => el.classList.add('hidden'), 2200);
    }

    openPuzzleModal(puzzle, onSolved) {
      const modal = document.getElementById('modal-puzzle');
      document.getElementById('puzzle-title').textContent = puzzle.title;
      document.getElementById('puzzle-instruction').textContent = puzzle.instruction;
      const board = document.getElementById('puzzle-board');
      const feedback = document.getElementById('puzzle-feedback');
      board.innerHTML = '';
      feedback.textContent = '';

      if (puzzle.type === 'match3' || puzzle.type === 'sequence4') {
        const expected = puzzle.sequence;
        let step = 0;
        const shuffled = [...expected].sort(() => Math.random() - 0.5);
        shuffled.forEach((sym) => {
          const tile = document.createElement('button');
          tile.type = 'button';
          tile.className = 'puzzle-tile';
          tile.textContent = sym;
          tile.onclick = () => {
            if (sym === expected[step]) {
              tile.classList.add('active-step');
              tile.disabled = true;
              step++;
              window.TimehopAudio.playCoin();
              if (step >= expected.length) {
                feedback.textContent = 'Unlocked! 🎉';
                window.TimehopAudio.playPuzzleWin();
                setTimeout(() => {
                  modal.classList.add('hidden');
                  onSolved();
                }, 450);
              }
            } else {
              window.TimehopAudio.playHurt();
              feedback.textContent = 'Oops! Try the sequence from the start!';
              step = 0;
              board.querySelectorAll('.puzzle-tile').forEach((b) => {
                b.classList.remove('active-step');
                b.disabled = false;
              });
            }
          };
          board.appendChild(tile);
        });
      } else {
        // toggleAll puzzle (Future & Space)
        const states = puzzle.sequence.map(() => false);
        const onIcon = puzzle.sequence[0] === '⚙️' ? '✨' : '⚡';
        puzzle.sequence.forEach((offIcon, idx) => {
          const tile = document.createElement('button');
          tile.type = 'button';
          tile.className = 'puzzle-tile';
          tile.textContent = offIcon;
          tile.onclick = () => {
            states[idx] = !states[idx];
            tile.textContent = states[idx] ? onIcon : offIcon;
            tile.classList.toggle('active-step', states[idx]);
            window.TimehopAudio.playCoin();
            if (states.every(Boolean)) {
              feedback.textContent = 'All Systems Powered! 🎉';
              window.TimehopAudio.playPuzzleWin();
              setTimeout(() => {
                modal.classList.add('hidden');
                onSolved();
              }, 450);
            }
          };
          board.appendChild(tile);
        });
      }

      modal.classList.remove('hidden');
    }
  }

  window.TimehopUI = UIController;
})();
