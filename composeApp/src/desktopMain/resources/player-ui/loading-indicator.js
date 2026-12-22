(() => {
  const easing = value => {
    const x = Math.max(0, Math.min(1, value));
    let low = 0;
    let high = 1;
    let t = x;
    for (let index = 0; index < 20; index += 1) {
      const inverse = 1 - t;
      const position = 3 * inverse * inverse * t * .333 + 3 * inverse * t * t * .667 + t * t * t;
      if (Math.abs(position - x) < 1e-7) break;
      if (position < x) low = t;
      else high = t;
      t = (low + high) / 2;
    }
    return 3 * (1 - t) * t * t + t * t * t;
  };

  window.createLoadingIndicator = canvas => {
    const context = canvas.getContext("2d");
    let colors = ["#2f6fed"];
    let active = false;
    let animation = null;
    let startedAt = null;

    const draw = timestamp => {
      if (startedAt === null) startedAt = timestamp;
      const width = canvas.clientWidth;
      const height = canvas.clientHeight;
      const density = window.devicePixelRatio || 1;
      const pixelWidth = Math.round(width * density);
      const pixelHeight = Math.round(height * density);
      if (canvas.width !== pixelWidth || canvas.height !== pixelHeight) {
        canvas.width = pixelWidth;
        canvas.height = pixelHeight;
      }
      context.setTransform(density, 0, 0, density, 0, 0);
      context.clearRect(0, 0, width, height);
      const frame = ((timestamp - startedAt) % 2000) / 2000 * 60;
      // the speech bubble (86 x 80 box): three typing dots, then the play button
      const scale = Math.min(width, height) / 86;
      const shape = new Path2D("M12 4h62a10 10 0 0 1 10 10v36a10 10 0 0 1-10 10H36L18 76l2-16h-8A10 10 0 0 1 2 50V14A10 10 0 0 1 12 4z");
      if (frame < 42) {
        for (let index = 0; index < 3; index += 1) {
          const bounce = Math.max(0, Math.sin(frame / 21 * 2 * Math.PI - index * .9));
          shape.moveTo(31 + index * 18, 33 - 7 * bounce);
          shape.arc(25 + index * 18, 33 - 7 * bounce, 6, 0, 2 * Math.PI);
        }
      } else {
        const grow = easing((frame - 42) / 5);
        shape.moveTo(45 - 11 * grow, 32 - 16 * grow);
        shape.lineTo(45 - 11 * grow, 32 + 16 * grow);
        shape.lineTo(45 + 16 * grow, 32);
        shape.closePath();
      }
      let brush = colors[0];
      if (colors.length > 1) {
        brush = context.createLinearGradient(0, 0, width, height);
        colors.forEach((color, index) => brush.addColorStop(index / (colors.length - 1), color));
      }
      context.fillStyle = brush;
      context.translate((width - 86 * scale) / 2, (height - 80 * scale) / 2);
      context.scale(scale, scale);
      context.fill(shape, "evenodd");
      animation = window.requestAnimationFrame(draw);
    };

    const updateAnimation = () => {
      if (active && !document.hidden) {
        if (animation === null) animation = window.requestAnimationFrame(draw);
      } else {
        window.cancelAnimationFrame(animation);
        animation = null;
        startedAt = null;
      }
    };

    document.addEventListener("visibilitychange", updateAnimation);

    return {
      setActive(value) {
        active = value;
        updateAnimation();
      },
      setColors(value) {
        colors = value;
      },
    };
  };
})();
