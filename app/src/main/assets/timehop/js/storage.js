(function () {
  const SAVE_KEY = 'timehop_save_v1';

  const CHARACTERS = [
    {
      id: 'leo',
      name: 'Leo the Explorer',
      desc: 'Brave kid adventurer with a golden time watch!',
      color: '#ff595e',
      accent: '#ffca3a',
      hat: 'explorer',
      costCoins: 0,
    },
    {
      id: 'maya',
      name: 'Maya the Inventor',
      desc: 'Clever gadget hero with glowing goggles!',
      color: '#1982c4',
      accent: '#80ffdb',
      hat: 'goggles',
      costCoins: 25,
    },
    {
      id: 'pip',
      name: 'Robo-Pip',
      desc: 'Friendly pocket robot powered by time sparks!',
      color: '#2ec4b6',
      accent: '#ff9f1c',
      hat: 'antenna',
      costCoins: 50,
    },
    {
      id: 'luna',
      name: 'Astro-Luna',
      desc: 'Star-hopping astronaut ready for any era!',
      color: '#8338ec',
      accent: '#ffd166',
      hat: 'helmet',
      costCoins: 85,
    },
  ];

  const ACHIEVEMENTS = [
    { id: 'first_jump', title: 'First Hop!', desc: 'Jump 10 times on your adventure.', target: 10, stat: 'totalJumps', rewardCoins: 15 },
    { id: 'coin_fan', title: 'Treasure Seeker', desc: 'Collect 30 shiny coins.', target: 30, stat: 'coinsCollected', rewardCoins: 25 },
    { id: 'dino_friend', title: 'Dino Pal', desc: 'Complete Dinosaur World.', target: 1, stat: 'worldsCompleted', rewardCoins: 30 },
    { id: 'puzzle_whiz', title: 'Puzzle Whiz', desc: 'Solve 2 time-travel puzzles.', target: 2, stat: 'puzzlesSolved', rewardCoins: 35 },
    { id: 'crystal_master', title: 'Crystal Collector', desc: 'Collect 6 Time Crystals.', target: 6, stat: 'crystalsCollected', rewardCoins: 45 },
    { id: 'time_legend', title: 'Master of Time', desc: 'Complete all 5 worlds!', target: 5, stat: 'worldsCompleted', rewardCoins: 100 },
  ];

  function todayKey() {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }

  function createDefaultSave() {
    return {
      coins: 0,
      crystals: 0,
      selectedCharacter: 'leo',
      unlockedCharacters: ['leo'],
      unlockedWorlds: ['dino'],
      worldProgress: {},
      stats: {
        totalJumps: 0,
        coinsCollected: 0,
        crystalsCollected: 0,
        puzzlesSolved: 0,
        worldsCompleted: 0,
        npcsMet: 0,
      },
      claimedAchievements: [],
      daily: {
        date: todayKey(),
        progress: { jumps: 0, coins: 0, worlds: 0 },
        claimed: [],
      },
      settings: {
        sfx: true,
        music: true,
        touchControls: 'auto',
        unlockAllWorlds: false,
      },
    };
  }

  function buildDailyChallenges(save) {
    const today = todayKey();
    if (!save.daily || save.daily.date !== today) {
      save.daily = {
        date: today,
        progress: { jumps: 0, coins: 0, worlds: 0 },
        claimed: [],
      };
    }
    return [
      { id: 'd_jump', title: 'Springy Feet', desc: 'Jump 15 times today', target: 15, current: save.daily.progress.jumps, rewardCoins: 20 },
      { id: 'd_coins', title: 'Coin Dash', desc: 'Collect 12 coins today', target: 12, current: save.daily.progress.coins, rewardCoins: 25 },
      { id: 'd_world', title: 'Era Hopper', desc: 'Finish 1 world today', target: 1, current: save.daily.progress.worlds, rewardCoins: 35 },
    ];
  }

  class StorageManager {
    constructor() {
      this.data = this.load();
    }

    load() {
      try {
        const raw = window.AndroidStorage
          ? window.AndroidStorage.getItem(SAVE_KEY)
          : localStorage.getItem(SAVE_KEY);
        if (!raw) return createDefaultSave();
        const parsed = JSON.parse(raw);
        const def = createDefaultSave();
        const merged = {
          ...def,
          ...parsed,
          stats: { ...def.stats, ...(parsed.stats || {}) },
          settings: { ...def.settings, ...(parsed.settings || {}) },
        };
        buildDailyChallenges(merged);
        return merged;
      } catch (_) {
        return createDefaultSave();
      }
    }

    save() {
      try {
        const serialized = JSON.stringify(this.data);
        if (window.AndroidStorage) {
          window.AndroidStorage.setItem(SAVE_KEY, serialized);
        } else {
          localStorage.setItem(SAVE_KEY, serialized);
        }
      } catch (_) {}
    }

    reset() {
      this.data = createDefaultSave();
      this.save();
    }

    getTotalStars() {
      return Object.values(this.data.worldProgress).reduce((sum, w) => sum + (w.stars || 0), 0);
    }

    isWorldUnlocked(worldId, index) {
      if (this.data.settings.unlockAllWorlds || index === 0) return true;
      return this.data.unlockedWorlds.includes(worldId);
    }

    recordRunStats({ jumps = 0, coins = 0 }) {
      buildDailyChallenges(this.data);
      this.data.stats.totalJumps += jumps;
      this.data.stats.coinsCollected += coins;
      this.data.daily.progress.jumps += jumps;
      this.data.daily.progress.coins += coins;
      this.save();
    }

    completeWorld(worldId, nextWorldId, { stars, coinsEarned, crystalsEarned, missionsDone, puzzleSolved, npcsMet }) {
      buildDailyChallenges(this.data);
      this.data.coins += coinsEarned;
      this.data.stats.coinsCollected += coinsEarned;
      this.data.daily.progress.coins += coinsEarned;
      this.data.daily.progress.worlds += 1;

      const prev = this.data.worldProgress[worldId] || { stars: 0, crystals: 0, missionsDone: 0, completed: false };
      const crystalGain = Math.max(0, crystalsEarned - (prev.crystals || 0));
      this.data.crystals += crystalGain;
      this.data.stats.crystalsCollected += crystalGain;

      if (puzzleSolved) this.data.stats.puzzlesSolved += 1;
      this.data.stats.npcsMet += npcsMet;

      this.data.worldProgress[worldId] = {
        stars: Math.max(prev.stars || 0, stars),
        crystals: Math.max(prev.crystals || 0, crystalsEarned),
        missionsDone: Math.max(prev.missionsDone || 0, missionsDone),
        completed: true,
      };

      this.data.stats.worldsCompleted = Object.values(this.data.worldProgress).filter((p) => p.completed).length;

      let newlyUnlocked = null;
      if (nextWorldId && !this.data.unlockedWorlds.includes(nextWorldId)) {
        this.data.unlockedWorlds.push(nextWorldId);
        newlyUnlocked = nextWorldId;
      }

      this.save();
      return { crystalGain, newlyUnlocked };
    }

    unlockWorldWithCoins(worldId, costCoins) {
      if (this.data.coins < costCoins) return false;
      this.data.coins -= costCoins;
      if (!this.data.unlockedWorlds.includes(worldId)) {
        this.data.unlockedWorlds.push(worldId);
      }
      this.save();
      return true;
    }

    getDailyChallenges() {
      const list = buildDailyChallenges(this.data);
      this.save();
      return list;
    }

    claimDaily(id, rewardCoins) {
      if (this.data.daily.claimed.includes(id)) return false;
      this.data.daily.claimed.push(id);
      this.data.coins += rewardCoins;
      this.save();
      return true;
    }

    claimAchievement(id, rewardCoins) {
      if (this.data.claimedAchievements.includes(id)) return false;
      this.data.claimedAchievements.push(id);
      this.data.coins += rewardCoins;
      this.save();
      return true;
    }
  }

  window.TIMEHOP_CHARACTERS = CHARACTERS;
  window.TIMEHOP_ACHIEVEMENTS = ACHIEVEMENTS;
  window.TimehopStorage = new StorageManager();
})();
