(function () {
  function drawRoundedRect(ctx, x, y, w, h, r, fill, stroke = '#232136', lw = 2.5) {
    const radius = Math.min(r, w / 2, h / 2);
    ctx.beginPath();
    ctx.moveTo(x + radius, y);
    ctx.lineTo(x + w - radius, y);
    ctx.quadraticCurveTo(x + w, y, x + w, y + radius);
    ctx.lineTo(x + w, y + h - radius);
    ctx.quadraticCurveTo(x + w, y + h, x + w - radius, y + h);
    ctx.lineTo(x + radius, y + h);
    ctx.quadraticCurveTo(x, y + h, x, y + h - radius);
    ctx.lineTo(x, y + radius);
    ctx.quadraticCurveTo(x, y, x + radius, y);
    ctx.closePath();
    if (fill) {
      ctx.fillStyle = fill;
      ctx.fill();
    }
    if (stroke && lw > 0) {
      ctx.lineWidth = lw;
      ctx.strokeStyle = stroke;
      ctx.stroke();
    }
  }

  function drawHeroSprite(ctx, charDef, x, y, w, h, facing, animTime, isMoving, onGround) {
    ctx.save();
    const bob = isMoving && onGround ? Math.abs(Math.sin(animTime * 12)) * 4 : Math.sin(animTime * 3) * 1.5;
    const stretchY = !onGround ? 1.07 : 1.0;
    const stretchX = !onGround ? 0.94 : 1.0;

    ctx.translate(x + w / 2, y + h);
    ctx.scale(facing * stretchX, stretchY);

    // Legs
    const legSwing = isMoving && onGround ? Math.sin(animTime * 14) * 6 : 0;
    drawRoundedRect(ctx, -11 + legSwing, -14, 9, 14, 4, '#2b2d42');
    drawRoundedRect(ctx, 2 - legSwing, -14, 9, 14, 4, '#2b2d42');

    // Cape / Backpack
    drawRoundedRect(ctx, -17, -34 - bob, 9, 18, 4, charDef.accent);

    // Body
    drawRoundedRect(ctx, -13, -34 - bob, 26, 22, 8, charDef.color);

    // Head
    ctx.beginPath();
    ctx.arc(0, -42 - bob, 14, 0, Math.PI * 2);
    ctx.fillStyle = '#ffe5d9';
    ctx.fill();
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = '#232136';
    ctx.stroke();

    // Eyes
    ctx.fillStyle = '#232136';
    ctx.beginPath();
    ctx.arc(5, -43 - bob, 2.3, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = '#ff8fa3';
    ctx.beginPath();
    ctx.arc(7, -38 - bob, 2.5, 0, Math.PI * 2);
    ctx.fill();

    // Gear / Hat by character
    if (charDef.hat === 'explorer') {
      drawRoundedRect(ctx, -15, -55 - bob, 30, 8, 4, charDef.accent);
      drawRoundedRect(ctx, -10, -61 - bob, 20, 8, 4, charDef.accent);
    } else if (charDef.hat === 'goggles') {
      drawRoundedRect(ctx, -12, -53 - bob, 24, 9, 4, charDef.accent);
      ctx.fillStyle = '#fff';
      ctx.beginPath();
      ctx.arc(6, -49 - bob, 4, 0, Math.PI * 2);
      ctx.fill();
    } else if (charDef.hat === 'antenna') {
      ctx.strokeStyle = '#232136';
      ctx.lineWidth = 2.5;
      ctx.beginPath();
      ctx.moveTo(0, -56 - bob);
      ctx.lineTo(0, -65 - bob);
      ctx.stroke();
      ctx.fillStyle = charDef.accent;
      ctx.beginPath();
      ctx.arc(0, -66 - bob, 4.5, 0, Math.PI * 2);
      ctx.fill();
      ctx.stroke();
    } else if (charDef.hat === 'helmet') {
      ctx.beginPath();
      ctx.arc(0, -42 - bob, 17, 0, Math.PI * 2);
      ctx.strokeStyle = '#90e0ef';
      ctx.lineWidth = 2.5;
      ctx.stroke();
    }

    ctx.restore();
  }

  function drawNpcSprite(ctx, npc, time) {
    const bob = Math.sin(time * 3 + npc.x) * 3;
    const cx = npc.x;
    const cy = npc.y - 28 + bob;
    ctx.save();
    if (npc.type === 'dino' || npc.type === 'babyDino') {
      const bodyCol = npc.type === 'dino' ? '#52b788' : '#ff9f1c';
      drawRoundedRect(ctx, cx - 22, cy - 8, 42, 26, 12, bodyCol);
      drawRoundedRect(ctx, cx + 6, cy - 28, 16, 26, 8, bodyCol);
      ctx.beginPath();
      ctx.arc(cx + 16, cy - 28, 11, 0, Math.PI * 2);
      ctx.fillStyle = bodyCol;
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = '#232136';
      ctx.stroke();
    } else if (npc.type === 'cat') {
      drawRoundedRect(ctx, cx - 16, cy - 12, 32, 32, 12, '#ffd166');
      ctx.beginPath();
      ctx.moveTo(cx - 12, cy - 12);
      ctx.lineTo(cx - 16, cy - 24);
      ctx.lineTo(cx - 4, cy - 14);
      ctx.closePath();
      ctx.fillStyle = '#ffd166';
      ctx.fill();
      ctx.stroke();
    } else if (npc.type === 'dragon') {
      drawRoundedRect(ctx, cx - 18, cy - 10, 36, 30, 12, '#ff595e');
      drawRoundedRect(ctx, cx - 24, cy - 6, 12, 14, 4, '#ffca3a');
    } else if (npc.type === 'robot') {
      drawRoundedRect(ctx, cx - 16, cy - 16, 32, 34, 8, '#90e0ef');
      drawRoundedRect(ctx, cx - 10, cy - 10, 20, 10, 4, '#232136', null, 0);
      ctx.fillStyle = '#00f5d4';
      ctx.fillRect(cx - 6, cy - 7, 4, 4);
      ctx.fillRect(cx + 2, cy - 7, 4, 4);
    } else {
      // alien
      drawRoundedRect(ctx, cx - 16, cy - 14, 32, 32, 14, '#80ed99');
    }

    // Speech indicator above NPC
    ctx.fillStyle = '#fff';
    ctx.strokeStyle = '#232136';
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.arc(cx, cy - 38, 12, 0, Math.PI * 2);
    ctx.fill();
    ctx.stroke();
    ctx.fillStyle = '#232136';
    ctx.font = 'bold 13px sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText('💬', cx, cy - 33);
    ctx.restore();
  }

  function drawEnemySprite(ctx, enemy, time) {
    const cx = enemy.x;
    const cy = enemy.y;
    const hop = Math.abs(Math.sin(time * 6 + enemy.minX)) * 5;
    ctx.save();
    const fill =
      enemy.kind === 'compy' ? '#e63946'
      : enemy.kind === 'scarabBot' ? '#9b5de5'
      : enemy.kind === 'guard' ? '#495057'
      : enemy.kind === 'drone' ? '#ff006e'
      : '#f72585';
    drawRoundedRect(ctx, cx - 16, cy - 26 - hop, 32, 26, 10, fill);
    // Angry cute eyes
    ctx.fillStyle = '#fff';
    ctx.beginPath();
    ctx.arc(cx - 6, cy - 16 - hop, 4, 0, Math.PI * 2);
    ctx.arc(cx + 6, cy - 16 - hop, 4, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = '#232136';
    ctx.beginPath();
    ctx.arc(cx - 5, cy - 16 - hop, 2, 0, Math.PI * 2);
    ctx.arc(cx + 7, cy - 16 - hop, 2, 0, Math.PI * 2);
    ctx.fill();
    ctx.restore();
  }

  function drawBackground(ctx, world, camX, vw, vh, time) {
    const p = world.palette;
    const grad = ctx.createLinearGradient(0, 0, 0, vh);
    grad.addColorStop(0, p.skyTop);
    grad.addColorStop(1, p.skyBottom);
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, vw, vh);

    // Space stars or sun/moon
    if (world.id === 'space' || world.id === 'future') {
      ctx.fillStyle = 'rgba(255,255,255,0.75)';
      for (let i = 0; i < 36; i++) {
        const sx = ((i * 193 - camX * 0.15) % vw + vw) % vw;
        const sy = (i * 67) % (vh * 0.6);
        const r = (i % 3) + 1;
        ctx.beginPath();
        ctx.arc(sx, sy, r, 0, Math.PI * 2);
        ctx.fill();
      }
    } else {
      ctx.fillStyle = '#ffca3a';
      ctx.beginPath();
      ctx.arc(vw * 0.84, 74, 34, 0, Math.PI * 2);
      ctx.fill();
    }

    // Parallax Back Hills / Pyramids / Towers
    ctx.fillStyle = p.hillBack;
    for (let i = -1; i < 8; i++) {
      const bx = i * 320 - ((camX * 0.25) % 320);
      if (world.id === 'egypt') {
        ctx.beginPath();
        ctx.moveTo(bx, vh);
        ctx.lineTo(bx + 140, 175);
        ctx.lineTo(bx + 280, vh);
        ctx.closePath();
        ctx.fill();
      } else if (world.id === 'future') {
        ctx.fillRect(bx + 30, 150 + (i % 3) * 30, 90, vh);
        ctx.fillRect(bx + 150, 180 + (i % 2) * 40, 110, vh);
      } else {
        ctx.beginPath();
        ctx.arc(bx + 160, vh - 40, 190, Math.PI, 0);
        ctx.fill();
      }
    }

    // Parallax Mid Hills / Castles / Planets
    ctx.fillStyle = p.hillFront;
    for (let i = -1; i < 9; i++) {
      const mx = i * 260 - ((camX * 0.45) % 260);
      if (world.id === 'medieval') {
        ctx.fillRect(mx + 40, 230, 120, vh);
        ctx.fillRect(mx + 50, 210, 22, 24);
        ctx.fillRect(mx + 125, 210, 22, 24);
      } else if (world.id === 'space') {
        ctx.beginPath();
        ctx.arc(mx + 120, 110 + (i % 2) * 45, 28, 0, Math.PI * 2);
        ctx.fill();
      } else {
        ctx.beginPath();
        ctx.arc(mx + 130, vh - 20, 145, Math.PI, 0);
        ctx.fill();
      }
    }

    // Drifting clouds in daytime worlds
    if (world.id !== 'space') {
      ctx.fillStyle = 'rgba(255,255,255,0.65)';
      for (let i = 0; i < 6; i++) {
        const cx = ((i * 290 + time * 14 - camX * 0.2) % (vw + 160) + (vw + 160)) % (vw + 160) - 80;
        const cy = 55 + (i % 3) * 36;
        ctx.beginPath();
        ctx.arc(cx, cy, 20, 0, Math.PI * 2);
        ctx.arc(cx + 22, cy - 6, 24, 0, Math.PI * 2);
        ctx.arc(cx + 46, cy, 18, 0, Math.PI * 2);
        ctx.fill();
      }
    }
  }

  function computeViewport(vw, vh) {
    const scale = Math.max(0.55, Math.min(vh / 450, vw / 480));
    const logicalW = vw / scale;
    const logicalH = vh / scale;
    const offsetY = Math.max(0, logicalH - 510);
    return { scale, logicalW, logicalH, offsetY };
  }

  function drawWorldScene(ctx, state, vw, vh) {
    const { world, player, camX, time, charDef, puzzleSolved } = state;
    const vp = computeViewport(vw, vh);
    drawBackground(ctx, world, camX, vw, vh, time);

    ctx.save();
    ctx.scale(vp.scale, vp.scale);
    ctx.translate(-camX, vp.offsetY);

    const p = world.palette;
    const groundFillH = Math.max(120, vp.logicalH - vp.offsetY - 370 + 40);

    // Ground Segments
    world.groundSegments.forEach((seg) => {
      drawRoundedRect(ctx, seg.x, 370, seg.w, groundFillH, 10, p.groundBottom, '#232136', 3);
      drawRoundedRect(ctx, seg.x, 370, seg.w, 20, 8, p.groundTop, '#232136', 3);
    });

    // Platforms
    world.platforms.forEach((plat) => {
      drawRoundedRect(ctx, plat.x, plat.y, plat.w, plat.h, 8, p.platformBody, '#232136', 2.5);
      drawRoundedRect(ctx, plat.x, plat.y, plat.w, 9, 6, p.platformTop, '#232136', 2);
    });

    // Puzzle Bridge (if solved!)
    if (world.puzzleBridge) {
      const b = world.puzzleBridge;
      if (puzzleSolved) {
        drawRoundedRect(ctx, b.x, b.y, b.w, b.h, 8, '#ffca3a', '#232136', 3);
      } else {
        ctx.save();
        ctx.setLineDash([8, 8]);
        ctx.strokeStyle = 'rgba(255,255,255,0.65)';
        ctx.lineWidth = 3;
        ctx.strokeRect(b.x, b.y, b.w, b.h);
        ctx.restore();
      }
    }

    // Secret Puzzle Door (if not solved!)
    if (world.puzzleDoor && !puzzleSolved) {
      const d = world.puzzleDoor;
      drawRoundedRect(ctx, d.x, d.y, d.w, d.h, 8, '#b5651d', '#232136', 3);
      ctx.fillStyle = '#ffca3a';
      ctx.font = 'bold 20px sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText('🔒', d.x + d.w / 2, d.y + d.h / 2 + 6);
    }

    // Puzzle Console
    if (world.puzzleConsole) {
      const pc = world.puzzleConsole;
      drawRoundedRect(ctx, pc.x - 18, pc.y, 36, 52, 8, puzzleSolved ? '#6bcb3d' : '#ffca3a', '#232136', 3);
      ctx.font = '20px sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText(puzzleSolved ? '✅' : '🧩', pc.x, pc.y + 32);
    }

    // Checkpoints
    state.checkpoints.forEach((cp) => {
      ctx.strokeStyle = '#232136';
      ctx.lineWidth = 4;
      ctx.beginPath();
      ctx.moveTo(cp.x, cp.y);
      ctx.lineTo(cp.x, cp.y - 54);
      ctx.stroke();
      drawRoundedRect(ctx, cp.x, cp.y - 54, 28, 20, 4, cp.active ? '#6bcb3d' : '#ff595e', '#232136', 2);
    });

    // Hazards
    world.hazards.forEach((hz) => {
      ctx.fillStyle = p.hazard;
      const count = Math.max(3, Math.floor(hz.w / 14));
      const step = hz.w / count;
      for (let i = 0; i < count; i++) {
        ctx.beginPath();
        ctx.moveTo(hz.x + i * step, hz.y + hz.h);
        ctx.lineTo(hz.x + i * step + step / 2, hz.y);
        ctx.lineTo(hz.x + (i + 1) * step, hz.y + hz.h);
        ctx.closePath();
        ctx.fill();
      }
    });

    // NPCs
    world.npcs.forEach((npc) => drawNpcSprite(ctx, npc, time));

    // Coins
    state.coins.forEach((c) => {
      if (c.collected) return;
      const bob = Math.sin(time * 5 + c.x) * 3;
      ctx.beginPath();
      ctx.arc(c.x, c.y + bob, 11, 0, Math.PI * 2);
      ctx.fillStyle = '#ffca3a';
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = '#232136';
      ctx.stroke();
      ctx.fillStyle = '#fff3b0';
      ctx.fillRect(c.x - 2, c.y + bob - 5, 4, 10);
    });

    // Specials (Eggs, Scarabs, Relics, Energy Cores, Cosmic Stars)
    ctx.font = '24px sans-serif';
    ctx.textAlign = 'center';
    state.specials.forEach((sp) => {
      if (sp.collected) return;
      const bob = Math.sin(time * 4 + sp.x) * 4;
      ctx.fillText(world.specialIcon, sp.x, sp.y + bob + 8);
    });

    // Time Crystals
    state.crystals.forEach((cr) => {
      if (cr.collected) return;
      const bob = Math.sin(time * 4.5 + cr.x) * 4;
      ctx.save();
      ctx.translate(cr.x, cr.y + bob);
      ctx.beginPath();
      ctx.moveTo(0, -15);
      ctx.lineTo(12, 0);
      ctx.lineTo(0, 15);
      ctx.lineTo(-12, 0);
      ctx.closePath();
      ctx.fillStyle = '#4cc9f0';
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = '#232136';
      ctx.stroke();
      ctx.restore();
    });

    // Enemies
    state.enemies.forEach((en) => {
      if (!en.alive) return;
      drawEnemySprite(ctx, en, time);
    });

    // Finish Swirling Time Portal
    const pt = world.portal;
    ctx.save();
    ctx.translate(pt.x, pt.y - 48);
    ctx.rotate(time * 2.2);
    ctx.beginPath();
    ctx.arc(0, 0, 34, 0, Math.PI * 2);
    ctx.fillStyle = '#7b2cbf';
    ctx.fill();
    ctx.lineWidth = 4;
    ctx.strokeStyle = '#ffca3a';
    ctx.stroke();
    ctx.beginPath();
    ctx.arc(0, 0, 20, 0, Math.PI * 1.5);
    ctx.strokeStyle = '#2ec4b6';
    ctx.lineWidth = 5;
    ctx.stroke();
    ctx.restore();

    // Player (blink softly if invulnerable)
    if (player.invulnTimer <= 0 || Math.floor(time * 16) % 2 === 0) {
      drawHeroSprite(
        ctx,
        charDef,
        player.x,
        player.y,
        player.w,
        player.h,
        player.facing,
        time,
        Math.abs(player.vx) > 15,
        player.onGround
      );
    }

    // Sparkle Particles
    state.particles.forEach((ptc) => {
      ctx.globalAlpha = Math.max(0, ptc.life / ptc.maxLife);
      ctx.fillStyle = ptc.color;
      ctx.beginPath();
      ctx.arc(ptc.x, ptc.y, ptc.size, 0, Math.PI * 2);
      ctx.fill();
      ctx.globalAlpha = 1;
    });

    ctx.restore();
  }

  window.TimehopRenderer = {
    drawWorldScene,
    drawHeroSprite,
    computeViewport,
  };
})();
