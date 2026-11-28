(function () {
  "use strict";

  const viewport = document.getElementById("map-viewport");
  const canvas = document.getElementById("galaxy-map-canvas");
  if (!viewport || !canvas) return;

  const ctx = canvas.getContext("2d", { alpha: false });
  if (!ctx) {
    viewport.classList.add("map-demo__viewport--fallback");
    return;
  }

  const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  const searchInput = document.getElementById("map-search");
  const hint = document.getElementById("map-hint");
  const card = document.getElementById("map-card");
  const cardClose = document.querySelector("[data-map-close]");
  const coords = document.getElementById("map-coords");
  const targetButtons = Array.from(document.querySelectorAll("[data-map-target]"));

  const markCard = {
    type: document.getElementById("map-card-type"),
    code: document.getElementById("map-card-code"),
    name: document.getElementById("map-card-name"),
    en: document.getElementById("map-card-en"),
    distance: document.getElementById("map-card-distance"),
    region: document.getElementById("map-card-region"),
    risk: document.getElementById("map-card-risk"),
    desc: document.getElementById("map-card-desc")
  };

  const WORLD = { width: 1600, height: 1000 };
  const HOME = { x: 795, y: 520, zoom: 1.12 };
  const MIN_ZOOM = 0.68;
  const MAX_ZOOM = 3.8;

  const destinations = [
    {
      id: "sol",
      name: "太阳系",
      en: "SOL SYSTEM",
      type: "恒星系统",
      code: "SOL",
      region: "猎户臂 · 本地泡",
      distance: "0.00 LY",
      risk: "LOW",
      riskLevel: 1,
      kind: "system",
      x: 760,
      y: 520,
      desc: "八大行星与数百颗卫星沿同一颗恒星运行。这里是 GALAXY MAP 的默认起点。"
    },
    {
      id: "earth",
      name: "地球",
      minor: true,
      en: "EARTH",
      type: "行星",
      code: "TERRA",
      region: "太阳系 · 地月系统",
      distance: "0.00 AU",
      risk: "LOW",
      riskLevel: 1,
      kind: "planet",
      x: 786,
      y: 535,
      desc: "人类文明的母星，也是所有星际航线的原点。轨道交通全天候运行。"
    },
    {
      id: "proxima",
      name: "比邻星 b",
      en: "PROXIMA CENTAURI B",
      type: "系外行星",
      code: "PC-B",
      region: "半人马座 · 宜居带",
      distance: "4.24 LY",
      risk: "MODERATE",
      riskLevel: 3,
      kind: "planet",
      x: 688,
      y: 604,
      desc: "潮汐锁定的岩石行星。晨昏线附近可能维持液态水，耀斑预警频繁。"
    },
    {
      id: "sirius",
      name: "天狼星",
      en: "SIRIUS",
      type: "双星系统",
      code: "A1V",
      region: "大犬座",
      distance: "8.60 LY",
      risk: "LOW",
      riskLevel: 2,
      kind: "star",
      x: 650,
      y: 452,
      desc: "夜空最明亮的恒星，与一颗白矮星共同构成双星系统。引力扰动持续存在。"
    },
    {
      id: "orion",
      name: "猎户座星云",
      en: "ORION NEBULA",
      type: "星云",
      code: "M42",
      region: "猎户臂 · 恒星形成区",
      distance: "1,344 LY",
      risk: "HIGH",
      riskLevel: 4,
      kind: "nebula",
      x: 946,
      y: 429,
      desc: "距离地球最近的大质量恒星形成区。高能星风与等离子风暴活动频繁。"
    },
    {
      id: "pleiades",
      name: "昴宿贸易中心",
      en: "PLEIADES EXCHANGE",
      type: "贸易中心",
      code: "M45",
      region: "猎户臂 · 昴宿贸易圈",
      distance: "444 LY",
      risk: "MODERATE",
      riskLevel: 2,
      kind: "trade",
      x: 1046,
      y: 510,
      desc: "七个星际商会共建的自由港。燃料、引擎与稀有矿物在这里完成交割。"
    },
    {
      id: "dyson",
      name: "戴森球·赫利俄斯",
      minor: true,
      en: "HELIOS DYSON SPHERE",
      type: "空间站",
      code: "HELIOS",
      region: "太阳系 · 太阳近轨",
      distance: "1.01 AU",
      risk: "LOW",
      riskLevel: 2,
      kind: "station",
      x: 735,
      y: 474,
      desc: "包裹太阳能量输出的人造巨构。外环开放民用停泊与日冕观测。"
    },
    {
      id: "andromeda",
      name: "仙女座星系",
      en: "ANDROMEDA GALAXY",
      type: "星系",
      code: "M31",
      region: "本星系群",
      distance: "2.54 MLY",
      risk: "MODERATE",
      riskLevel: 2,
      kind: "galaxy",
      x: 1284,
      y: 276,
      desc: "本星系群最大的旋涡星系，正在以每秒 110 公里的速度靠近银河系。"
    },
    {
      id: "relic",
      name: "未知文明遗迹·回声",
      en: "ECHO RUINS",
      type: "文明遗迹",
      code: "X-01",
      region: "未知回廊",
      distance: "12,000 LY",
      risk: "EXTREME",
      riskLevel: 5,
      kind: "relic",
      x: 1166,
      y: 690,
      desc: "一座不属于任何已知文明的黑色环形遗迹。每隔 47 分钟发出一次定向信号。"
    },
    {
      id: "sagittarius",
      name: "人马座 A*",
      en: "SAGITTARIUS A*",
      type: "危险区域",
      code: "SGR-A",
      region: "银河系 · 银心",
      distance: "26,000 LY",
      risk: "EXTREME",
      riskLevel: 5,
      kind: "danger",
      x: 984,
      y: 742,
      desc: "银河系中心的超大质量黑洞。外围设置永久警戒线，禁止在引力井内停车。"
    }
  ];

  const byId = new Map(destinations.map((destination) => [destination.id, destination]));

  const regions = [
    {
      id: "milky-way",
      name: "MILKY WAY / 银河系",
      x: 818,
      y: 520,
      radius: 458,
      color: "#87989f",
      dash: true,
      quiet: true
    },
    {
      id: "orion-arm",
      name: "ORION ARM / 猎户臂",
      x: 824,
      y: 514,
      radius: 326,
      color: "#8aa1a9",
      dash: false
    },
    {
      id: "unknown",
      name: "UNKNOWN CORRIDOR / 未知回廊",
      x: 1168,
      y: 682,
      radius: 214,
      color: "#a59d8d",
      dash: true
    },
    {
      id: "sgr",
      name: "SGR-A* / 银心引力井",
      x: 992,
      y: 740,
      radius: 178,
      color: "#b97868",
      dash: true
    }
  ];

  const lanes = [
    ["sol", "sirius"],
    ["sol", "orion"],
    ["sol", "proxima"],
    ["sol", "pleiades"],
    ["pleiades", "orion"],
    ["orion", "andromeda"],
    ["pleiades", "andromeda"],
    ["pleiades", "relic"],
    ["dyson", "orion"]
  ];

  const kindColor = {
    system: "#e3d5b2",
    star: "#dfd0aa",
    planet: "#b8d4de",
    nebula: "#cfc1bd",
    trade: "#d0bf91",
    station: "#a3c7c2",
    galaxy: "#bcc7d4",
    relic: "#b8b09f",
    danger: "#b97868"
  };

  const riskColor = {
    LOW: "#93b8b1",
    MODERATE: "#c6b686",
    HIGH: "#c28d70",
    EXTREME: "#b97868"
  };

  function seededRandom(seed) {
    let state = seed >>> 0;
    return function random() {
      state |= 0;
      state = (state + 0x6D2B79F5) | 0;
      let t = state;
      t = Math.imul(t ^ (t >>> 15), t | 1);
      t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  }

  const random = seededRandom(30260218);
  const stars = Array.from({ length: 320 }, () => ({
    x: random(),
    y: random(),
    radius: 0.25 + random() * 1.05,
    alpha: 0.08 + random() * 0.45,
    warm: random() > 0.88,
    phase: random() * Math.PI * 2,
    depth: 0.35 + random() * 0.9
  }));
  const minorStars = Array.from({ length: 26 }, () => ({
    x: random(),
    y: random(),
    radius: 0.7 + random() * 1.3,
    alpha: 0.2 + random() * 0.3
  }));

  class GalaxyMap {
    constructor() {
      this.camera = { x: HOME.x, y: HOME.y, zoom: HOME.zoom };
      this.targetCamera = null;
      this.pointers = new Map();
      this.gesture = null;
      this.hasDragged = false;
      this.totalMovement = 0;
      this.width = 0;
      this.height = 0;
      this.baseScale = 1;
      this.selected = null;
      this.hovered = null;
      this.query = "";
      this.visible = true;
      this.destroyed = false;
      this.lastFrame = 0;
      this.tick = 0;
      this.frame = null;
      this.defaultHint = window.matchMedia("(pointer: coarse)").matches
        ? "单指拖动 · 双指缩放 · 轻触查看"
        : "拖动平移 · 滚轮缩放 · 点击目的地";

      this._bind();
      this._observe();
      this._resize();
      this._updateHint();
      this._draw(performance.now());
      this._startAnimation();

      if (document.fonts && document.fonts.ready) {
        document.fonts.ready.then(() => this._draw(performance.now()));
      }
    }

    _bind() {
      window.addEventListener("resize", () => this._resize(), { passive: true });

      if ("ResizeObserver" in window) {
        this.resizeObserver = new ResizeObserver(() => this._resize());
        this.resizeObserver.observe(viewport);
      }

      document.querySelectorAll("[data-map-zoom-in]").forEach((button) => {
        button.addEventListener("click", () => this._zoomFromCenter(1.2));
      });
      document.querySelectorAll("[data-map-zoom-out]").forEach((button) => {
        button.addEventListener("click", () => this._zoomFromCenter(1 / 1.2));
      });
      document.querySelectorAll("[data-map-reset]").forEach((button) => {
        button.addEventListener("click", () => {
          if (reduceMotion) {
            this.camera = { ...HOME };
            this.targetCamera = null;
          } else {
            this.targetCamera = { ...HOME };
          }
          this.selected = null;
          this._hideCard();
          this._updateHint();
          this._draw(performance.now());
        });
      });

      canvas.addEventListener("pointerdown", (event) => this._pointerDown(event));
      canvas.addEventListener("pointermove", (event) => this._pointerMove(event));
      canvas.addEventListener("pointerup", (event) => this._pointerUp(event));
      canvas.addEventListener("pointercancel", (event) => this._pointerUp(event, true));
      canvas.addEventListener("pointerleave", () => {
        if (!this.pointers.size) {
          this.hovered = null;
          canvas.style.cursor = "grab";
        }
      });

      canvas.addEventListener("wheel", (event) => {
        event.preventDefault();
        const rect = canvas.getBoundingClientRect();
        const point = {
          x: event.clientX - rect.left,
          y: event.clientY - rect.top
        };
        const factor = Math.exp(-event.deltaY * 0.00125);
        this._zoomAt(factor, point);
      }, { passive: false });

      if (searchInput) {
        searchInput.addEventListener("input", () => {
          this.query = searchInput.value.trim().toLowerCase();
          if (this.targetCamera) this.targetCamera = null;
          if (this.selected) {
            const stillVisible = this._filtered().some((destination) => destination.id === this.selected);
            if (!stillVisible) {
              this.selected = null;
              this._hideCard();
            }
          }
          this._updateHint();
          this._draw(performance.now());
        });
        searchInput.addEventListener("keydown", (event) => {
          if (event.key === "Enter") {
            event.preventDefault();
            const match = this._filtered()[0];
            if (match) this._select(match.id, true);
          }
          if (event.key === "Escape") {
            searchInput.value = "";
            this.query = "";
            this._updateHint();
            this._draw(performance.now());
            searchInput.blur();
          }
        });
      }

      if (cardClose) {
        cardClose.addEventListener("click", () => {
          this.selected = null;
          this._hideCard();
          this._draw(performance.now());
        });
      }

      targetButtons.forEach((button) => {
        button.addEventListener("click", () => {
          const id = button.dataset.mapTarget;
          if (byId.has(id)) this._select(id, true);
        });
      });

      document.addEventListener("keydown", (event) => {
        if (event.key === "Escape" && this.selected) {
          this.selected = null;
          this._hideCard();
          this._draw(performance.now());
        }
      });
    }

    _observe() {
      if (!("IntersectionObserver" in window)) {
        this.visible = true;
        return;
      }
      this.observer = new IntersectionObserver((entries) => {
        this.visible = entries.some((entry) => entry.isIntersecting);
        if (this.visible) this._startAnimation();
      }, { threshold: 0.05 });
      this.observer.observe(viewport);

      document.addEventListener("visibilitychange", () => {
        if (!document.hidden) this._startAnimation();
      });
    }

    _resize() {
      const rect = viewport.getBoundingClientRect();
      const width = Math.max(1, Math.round(rect.width));
      const height = Math.max(1, Math.round(rect.height));
      if (width === this.width && height === this.height) return;

      this.width = width;
      this.height = height;
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      canvas.width = Math.round(width * dpr);
      canvas.height = Math.round(height * dpr);
      canvas.style.width = `${width}px`;
      canvas.style.height = `${height}px`;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      this.baseScale = Math.max(width / WORLD.width, height / WORLD.height);
      this._draw(performance.now());
    }

    _scale() {
      return this.baseScale * this.camera.zoom;
    }

    _worldToScreen(x, y) {
      const scale = this._scale();
      return {
        x: (x - this.camera.x) * scale + this.width / 2,
        y: (y - this.camera.y) * scale + this.height / 2
      };
    }

    _screenToWorld(x, y) {
      const scale = this._scale();
      return {
        x: (x - this.width / 2) / scale + this.camera.x,
        y: (y - this.height / 2) / scale + this.camera.y
      };
    }

    _clampCamera() {
      const scale = this._scale();
      const halfW = this.width / (2 * scale);
      const halfH = this.height / (2 * scale);
      const marginX = Math.min(170, halfW * 0.4);
      const marginY = Math.min(150, halfH * 0.4);
      this.camera.x = Math.min(WORLD.width - marginX, Math.max(marginX, this.camera.x));
      this.camera.y = Math.min(WORLD.height - marginY, Math.max(marginY, this.camera.y));
    }

    _zoomAt(factor, point) {
      const oldZoom = this.camera.zoom;
      const nextZoom = Math.min(MAX_ZOOM, Math.max(MIN_ZOOM, oldZoom * factor));
      if (Math.abs(nextZoom - oldZoom) < 0.0001) return;

      const world = this._screenToWorld(point.x, point.y);
      this.camera.zoom = nextZoom;
      const scale = this._scale();
      this.camera.x = world.x - (point.x - this.width / 2) / scale;
      this.camera.y = world.y - (point.y - this.height / 2) / scale;
      this._clampCamera();
      this.targetCamera = null;
      this._draw(performance.now());
    }

    _zoomFromCenter(factor) {
      this._zoomAt(factor, { x: this.width / 2, y: this.height / 2 });
    }

    _pointerDown(event) {
      if (event.pointerType === "mouse" && event.button !== 0) return;
      const rect = canvas.getBoundingClientRect();
      this.pointers.set(event.pointerId, {
        x: event.clientX - rect.left,
        y: event.clientY - rect.top
      });
      this.totalMovement = 0;
      this.hasDragged = this.pointers.size > 1;
      this.dragging = true;
      this.gesture = null;
      viewport.classList.add("is-dragging");
      canvas.setPointerCapture?.(event.pointerId);
      if (this.pointers.size > 1) this.gesture = this._gestureMetrics();
    }

    _pointerMove(event) {
      const rect = canvas.getBoundingClientRect();
      const point = {
        x: event.clientX - rect.left,
        y: event.clientY - rect.top
      };

      if (!this.pointers.has(event.pointerId)) {
        if (event.pointerType === "mouse") this._updateHover(point);
        return;
      }

      const previous = new Map(this.pointers);
      const oldPoint = previous.get(event.pointerId);
      this.pointers.set(event.pointerId, point);

      if (this.pointers.size >= 2) {
        const currentMetrics = this._gestureMetrics();
        if (this.gesture && currentMetrics.distance > 0) {
          const world = this._screenToWorld(this.gesture.center.x, this.gesture.center.y);
          const ratio = currentMetrics.distance / this.gesture.distance;
          const nextZoom = Math.min(MAX_ZOOM, Math.max(MIN_ZOOM, this.camera.zoom * ratio));
          this.camera.zoom = nextZoom;
          const scale = this._scale();
          this.camera.x = world.x - (currentMetrics.center.x - this.width / 2) / scale;
          this.camera.y = world.y - (currentMetrics.center.y - this.height / 2) / scale;
          this._clampCamera();
          this.totalMovement += 8;
          this.hasDragged = true;
        }
        this.gesture = currentMetrics;
        this.targetCamera = null;
        this._draw(performance.now());
        return;
      }

      if (!oldPoint) return;
      const dx = point.x - oldPoint.x;
      const dy = point.y - oldPoint.y;
      this.totalMovement += Math.hypot(dx, dy);
      if (this.totalMovement > 4) this.hasDragged = true;

      const scale = this._scale();
      this.camera.x -= dx / scale;
      this.camera.y -= dy / scale;
      this._clampCamera();
      this.targetCamera = null;
      canvas.style.cursor = "grabbing";
      this._draw(performance.now());
    }

    _pointerUp(event, cancelled) {
      const point = this.pointers.get(event.pointerId);
      this.pointers.delete(event.pointerId);
      if (this.pointers.size < 2) this.gesture = null;
      if (this.pointers.size === 0) {
        this.dragging = false;
        viewport.classList.remove("is-dragging");
        canvas.style.cursor = "grab";
        if (!cancelled && !this.hasDragged && point) {
          this._selectAt(point);
        }
      }
      if (this.pointers.size === 1) {
        this.hasDragged = true;
      }
    }

    _gestureMetrics() {
      const points = Array.from(this.pointers.values());
      const center = points.reduce((acc, point) => ({
        x: acc.x + point.x / points.length,
        y: acc.y + point.y / points.length
      }), { x: 0, y: 0 });
      const distance = points.length >= 2
        ? Math.hypot(points[0].x - points[1].x, points[0].y - points[1].y)
        : 0;
      return { center, distance };
    }

    _updateHover(point) {
      if (this.dragging) return;
      const hit = this._hitTest(point);
      this.hovered = hit ? hit.id : null;
      canvas.style.cursor = hit ? "pointer" : "grab";
      this._draw(performance.now());
    }

    _selectAt(point) {
      const hit = this._hitTest(point);
      if (hit) this._select(hit.id, false);
      else {
        this.selected = null;
        this._hideCard();
        this._draw(performance.now());
      }
    }

    _hitTest(point) {
      const targets = this._filtered().slice().reverse();
      let closest = null;
      targets.forEach((destination) => {
        const screen = this._worldToScreen(destination.x, destination.y);
        const distance = Math.hypot(point.x - screen.x, point.y - screen.y);
        const radius = destination.kind === "galaxy" || destination.kind === "nebula" ? 25 : 19;
        if (distance <= radius && (!closest || distance < closest.distance)) {
          closest = { id: destination.id, distance };
        }
      });
      return closest ? byId.get(closest.id) : null;
    }

    _filtered() {
      if (!this.query) return destinations;
      return destinations.filter((destination) => {
        const haystack = [
          destination.name,
          destination.en,
          destination.type,
          destination.region,
          destination.code
        ].join(" ").toLowerCase();
        return haystack.includes(this.query);
      });
    }

    _select(id, fly) {
      const destination = byId.get(id);
      if (!destination) return;
      this.selected = id;
      const color = riskColor[destination.risk] || riskColor.LOW;

      if (markCard.type) markCard.type.textContent = destination.type;
      if (markCard.code) markCard.code.textContent = destination.code;
      if (markCard.name) markCard.name.textContent = destination.name;
      if (markCard.en) markCard.en.textContent = destination.en;
      if (markCard.distance) markCard.distance.textContent = destination.distance;
      if (markCard.region) markCard.region.textContent = destination.region;
      if (markCard.risk) {
        markCard.risk.textContent = destination.risk;
        markCard.risk.style.color = color;
      }
      if (markCard.desc) markCard.desc.textContent = destination.desc;

      if (card) card.hidden = false;
      viewport.classList.add("has-selection");
      targetButtons.forEach((button) => {
        button.classList.toggle("is-active", button.dataset.mapTarget === id);
      });

      if (fly) {
        const target = {
          x: destination.x,
          y: destination.y,
          zoom: Math.max(this.camera.zoom, 1.35)
        };
        if (reduceMotion) {
          this.camera = { ...target };
          this.targetCamera = null;
        } else {
          this.targetCamera = target;
          this._startAnimation();
        }
      }

      this._draw(performance.now());
    }

    _updateHint() {
      if (!hint) return;
      if (!this.query) {
        hint.textContent = this.defaultHint;
        return;
      }
      const matches = this._filtered().length;
      hint.textContent = matches
        ? `${matches} 个坐标匹配 · 按 Enter 定位`
        : "未找到坐标 · 试试“星云”或“地球”";
    }

    _hideCard() {
      if (card) card.hidden = true;
      viewport.classList.remove("has-selection");
      targetButtons.forEach((button) => button.classList.remove("is-active"));
    }

    _projectPoint(point) {
      return this._worldToScreen(point.x, point.y);
    }

    _draw(timestamp) {
      if (!this.width || !this.height) return;
      this.tick = timestamp;
      const width = this.width;
      const height = this.height;

      ctx.save();
      ctx.fillStyle = "#050708";
      ctx.fillRect(0, 0, width, height);

      this._drawStars(timestamp);
      this._drawAtmosphere();
      this._drawWorld();
      this._drawLabels();
      this._drawScale();
      ctx.restore();

      if (this.targetCamera) {
        this.camera.x += (this.targetCamera.x - this.camera.x) * 0.12;
        this.camera.y += (this.targetCamera.y - this.camera.y) * 0.12;
        this.camera.zoom += (this.targetCamera.zoom - this.camera.zoom) * 0.12;
        this._clampCamera();
        if (
          Math.abs(this.camera.x - this.targetCamera.x) < 0.7 &&
          Math.abs(this.camera.y - this.targetCamera.y) < 0.7 &&
          Math.abs(this.camera.zoom - this.targetCamera.zoom) < 0.01
        ) {
          this.camera = { ...this.targetCamera };
          this.targetCamera = null;
        }
      }
    }

    _drawStars(timestamp) {
      const width = this.width;
      const height = this.height;
      const driftX = -(this.camera.x - HOME.x) * 0.045;
      const driftY = -(this.camera.y - HOME.y) * 0.045;

      stars.forEach((star) => {
        const x = ((star.x * width + driftX * star.depth) % width + width) % width;
        const y = ((star.y * height + driftY * star.depth) % height + height) % height;
        const twinkle = reduceMotion ? 1 : 0.78 + Math.sin(timestamp * 0.00035 + star.phase) * 0.22;
        ctx.globalAlpha = Math.min(1, star.alpha * twinkle);
        ctx.fillStyle = star.warm ? "#d9d1bd" : "#d4e4e9";
        ctx.beginPath();
        ctx.arc(x, y, star.radius, 0, Math.PI * 2);
        ctx.fill();
      });

      minorStars.forEach((star, index) => {
        const x = ((star.x * width - (this.camera.x - HOME.x) * 0.08) % width + width) % width;
        const y = ((star.y * height - (this.camera.y - HOME.y) * 0.08) % height + height) % height;
        ctx.globalAlpha = star.alpha * 0.5;
        ctx.strokeStyle = "#d8e7eb";
        ctx.lineWidth = 0.55;
        const length = index % 4 === 0 ? 5 : 3;
        ctx.beginPath();
        ctx.moveTo(x - length, y);
        ctx.lineTo(x + length, y);
        ctx.moveTo(x, y - length);
        ctx.lineTo(x, y + length);
        ctx.stroke();
      });

      ctx.globalAlpha = 1;
    }

    _drawAtmosphere() {
      const gradient = ctx.createRadialGradient(
        this.width * 0.62,
        this.height * 0.39,
        0,
        this.width * 0.62,
        this.height * 0.39,
        Math.max(this.width, this.height) * 0.65
      );
      gradient.addColorStop(0, "rgba(57, 79, 88, 0.12)");
      gradient.addColorStop(0.55, "rgba(24, 38, 45, 0.045)");
      gradient.addColorStop(1, "rgba(5, 7, 8, 0)");
      ctx.fillStyle = gradient;
      ctx.fillRect(0, 0, this.width, this.height);
    }

    _drawWorld() {
      const scale = this._scale();
      const originX = this.width / 2 - this.camera.x * scale;
      const originY = this.height / 2 - this.camera.y * scale;

      ctx.save();
      ctx.translate(originX, originY);
      ctx.scale(scale, scale);

      // Very quiet coordinate grid.
      ctx.lineWidth = 0.55 / scale;
      ctx.strokeStyle = "rgba(159, 191, 201, 0.07)";
      ctx.setLineDash([]);
      const gridStep = 100;
      for (let x = 0; x <= WORLD.width; x += gridStep) {
        ctx.beginPath();
        ctx.moveTo(x, 0);
        ctx.lineTo(x, WORLD.height);
        ctx.stroke();
      }
      for (let y = 0; y <= WORLD.height; y += gridStep) {
        ctx.beginPath();
        ctx.moveTo(0, y);
        ctx.lineTo(WORLD.width, y);
        ctx.stroke();
      }

      regions.forEach((region) => {
        const gradient = ctx.createRadialGradient(
          region.x, region.y, 0,
          region.x, region.y, region.radius
        );
        const alpha = region.quiet ? 0.028 : region.color === "#b97868" ? 0.07 : 0.052;
        gradient.addColorStop(0, this._rgba(region.color, alpha));
        gradient.addColorStop(1, this._rgba(region.color, 0));
        ctx.fillStyle = gradient;
        ctx.beginPath();
        ctx.arc(region.x, region.y, region.radius, 0, Math.PI * 2);
        ctx.fill();

        ctx.strokeStyle = this._rgba(region.color, region.quiet ? 0.12 : 0.18);
        ctx.lineWidth = 0.7 / scale;
        if (region.dash) ctx.setLineDash([3 / scale, 7 / scale]);
        ctx.beginPath();
        ctx.arc(region.x, region.y, region.radius, 0, Math.PI * 2);
        ctx.stroke();
        ctx.setLineDash([]);
      });

      ctx.font = `${7 / scale}px "IBM Plex Mono", monospace`;
      ctx.textAlign = "left";
      ctx.textBaseline = "alphabetic";
      regions.forEach((region) => {
        const label = region.name.split(" / ")[0];
        ctx.fillStyle = this._rgba(region.color, region.quiet ? 0.22 : 0.3);
        ctx.fillText(label, region.x - region.radius * 0.74, region.y - region.radius * 0.78);
      });

      lanes.forEach(([fromId, toId], index) => {
        const from = byId.get(fromId);
        const to = byId.get(toId);
        if (!from || !to || !this._isVisible(from) || !this._isVisible(to)) return;
        const mid = {
          x: (from.x + to.x) / 2 + (index % 2 === 0 ? 20 : -20),
          y: (from.y + to.y) / 2 + (index % 2 === 0 ? -26 : 22)
        };
        ctx.strokeStyle = "rgba(157, 186, 196, 0.12)";
        ctx.lineWidth = 0.7 / scale;
        ctx.setLineDash([2 / scale, 8 / scale]);
        ctx.beginPath();
        ctx.moveTo(from.x, from.y);
        ctx.quadraticCurveTo(mid.x, mid.y, to.x, to.y);
        ctx.stroke();
        ctx.setLineDash([]);
      });

      this._drawActiveRoute(scale);

      const filtered = new Set(this._filtered().map((destination) => destination.id));
      destinations.slice().sort((a, b) => {
        const selectedA = a.id === this.selected ? 1 : 0;
        const selectedB = b.id === this.selected ? 1 : 0;
        return selectedA - selectedB;
      }).forEach((destination) => {
        this._drawDestination(destination, scale, filtered.has(destination.id));
      });

      ctx.restore();
    }

    _drawActiveRoute(scale) {
      const origin = byId.get("sol");
      const target = byId.get(this.selected || "orion");
      if (!origin || !target || origin.id === target.id) return;

      const midpoint = {
        x: (origin.x + target.x) / 2 + (target.y - origin.y) * 0.12,
        y: (origin.y + target.y) / 2 - (target.x - origin.x) * 0.09
      };
      const color = "#b9dce8";

      ctx.strokeStyle = this._rgba(color, 0.18);
      ctx.lineWidth = 5 / scale;
      ctx.beginPath();
      ctx.moveTo(origin.x, origin.y);
      ctx.quadraticCurveTo(midpoint.x, midpoint.y, target.x, target.y);
      ctx.stroke();

      ctx.strokeStyle = this._rgba(color, 0.65);
      ctx.lineWidth = 1.2 / scale;
      ctx.beginPath();
      ctx.moveTo(origin.x, origin.y);
      ctx.quadraticCurveTo(midpoint.x, midpoint.y, target.x, target.y);
      ctx.stroke();

      const t = reduceMotion ? 0.56 : (this.tick * 0.000035) % 1;
      const one = 1 - t;
      const marker = {
        x: one * one * origin.x + 2 * one * t * midpoint.x + t * t * target.x,
        y: one * one * origin.y + 2 * one * t * midpoint.y + t * t * target.y
      };
      const glow = ctx.createRadialGradient(marker.x, marker.y, 0, marker.x, marker.y, 12 / scale);
      glow.addColorStop(0, "rgba(227, 246, 252, 0.92)");
      glow.addColorStop(1, "rgba(185, 220, 232, 0)");
      ctx.fillStyle = glow;
      ctx.beginPath();
      ctx.arc(marker.x, marker.y, 12 / scale, 0, Math.PI * 2);
      ctx.fill();
      ctx.fillStyle = "#e0f1f6";
      ctx.beginPath();
      ctx.arc(marker.x, marker.y, 1.6 / scale, 0, Math.PI * 2);
      ctx.fill();
    }

    _drawDestination(destination, scale, matches) {
      if (!this._isVisible(destination)) return;
      const selected = destination.id === this.selected;
      const hovered = destination.id === this.hovered;
      const dimmed = !matches;
      const color = kindColor[destination.kind] || "#c5d5da";
      const alpha = dimmed ? 0.2 : 1;

      ctx.save();
      ctx.globalAlpha = alpha;

      const glowRadius = (destination.kind === "nebula" ? 46 : destination.kind === "galaxy" ? 32 : 22) / scale;
      const glow = ctx.createRadialGradient(destination.x, destination.y, 0, destination.x, destination.y, glowRadius);
      glow.addColorStop(0, this._rgba(color, destination.kind === "danger" ? 0.2 : 0.18));
      glow.addColorStop(1, this._rgba(color, 0));
      ctx.fillStyle = glow;
      ctx.beginPath();
      ctx.arc(destination.x, destination.y, glowRadius, 0, Math.PI * 2);
      ctx.fill();

      if (selected) {
        ctx.strokeStyle = this._rgba("#d7edf5", 0.82);
        ctx.lineWidth = 1 / scale;
        ctx.beginPath();
        ctx.arc(destination.x, destination.y, 11 / scale, 0, Math.PI * 2);
        ctx.stroke();
        this._drawTicks(destination.x, destination.y, 16 / scale, 5 / scale, this._rgba("#d7edf5", 0.8));
      } else if (hovered) {
        ctx.strokeStyle = this._rgba(color, 0.55);
        ctx.lineWidth = 0.8 / scale;
        ctx.beginPath();
        ctx.arc(destination.x, destination.y, 9 / scale, 0, Math.PI * 2);
        ctx.stroke();
      }

      switch (destination.kind) {
        case "system": {
          ctx.strokeStyle = this._rgba(color, 0.85);
          ctx.lineWidth = 1 / scale;
          ctx.beginPath();
          ctx.arc(destination.x, destination.y, 4.8 / scale, 0, Math.PI * 2);
          ctx.stroke();
          ctx.fillStyle = color;
          ctx.beginPath();
          ctx.arc(destination.x, destination.y, 2.2 / scale, 0, Math.PI * 2);
          ctx.fill();
          ctx.strokeStyle = this._rgba(color, 0.34);
          ctx.beginPath();
          ctx.arc(destination.x, destination.y, 8 / scale, 0, Math.PI * 2);
          ctx.stroke();
          break;
        }
        case "star": {
          this._drawTicks(destination.x, destination.y, 7.5 / scale, 3 / scale, this._rgba(color, 0.55));
          ctx.fillStyle = color;
          ctx.beginPath();
          ctx.arc(destination.x, destination.y, 2.4 / scale, 0, Math.PI * 2);
          ctx.fill();
          break;
        }
        case "planet": {
          ctx.fillStyle = this._rgba(color, 0.9);
          ctx.beginPath();
          ctx.arc(destination.x, destination.y, 2.1 / scale, 0, Math.PI * 2);
          ctx.fill();
          ctx.strokeStyle = this._rgba(color, 0.45);
          ctx.lineWidth = 0.7 / scale;
          ctx.beginPath();
          ctx.ellipse(destination.x, destination.y, 5.4 / scale, 1.7 / scale, -0.36, 0, Math.PI * 2);
          ctx.stroke();
          break;
        }
        case "nebula": {
          for (let i = 0; i < 4; i += 1) {
            const ox = (i % 2 === 0 ? -1 : 1) * (i + 1) * 3.2 / scale;
            const oy = (i - 1.5) * 2.4 / scale;
            const cloud = ctx.createRadialGradient(destination.x + ox, destination.y + oy, 0, destination.x + ox, destination.y + oy, 10 / scale);
            cloud.addColorStop(0, this._rgba(color, 0.13));
            cloud.addColorStop(1, this._rgba(color, 0));
            ctx.fillStyle = cloud;
            ctx.beginPath();
            ctx.arc(destination.x + ox, destination.y + oy, 10 / scale, 0, Math.PI * 2);
            ctx.fill();
          }
          ctx.fillStyle = this._rgba(color, 0.95);
          ctx.beginPath();
          ctx.arc(destination.x, destination.y, 1.7 / scale, 0, Math.PI * 2);
          ctx.fill();
          break;
        }
        case "trade":
        case "station": {
          ctx.strokeStyle = this._rgba(color, 0.88);
          ctx.lineWidth = 0.9 / scale;
          ctx.beginPath();
          ctx.arc(destination.x, destination.y, 4.5 / scale, 0, Math.PI * 2);
          ctx.stroke();
          ctx.beginPath();
          ctx.moveTo(destination.x, destination.y - 7 / scale);
          ctx.lineTo(destination.x + 7 / scale, destination.y);
          ctx.lineTo(destination.x, destination.y + 7 / scale);
          ctx.lineTo(destination.x - 7 / scale, destination.y);
          ctx.closePath();
          ctx.stroke();
          break;
        }
        case "galaxy": {
          ctx.strokeStyle = this._rgba(color, 0.4);
          ctx.lineWidth = 0.6 / scale;
          ctx.beginPath();
          ctx.ellipse(destination.x, destination.y, 13 / scale, 5 / scale, -0.52, 0, Math.PI * 2);
          ctx.stroke();
          ctx.fillStyle = color;
          ctx.beginPath();
          ctx.arc(destination.x, destination.y, 1.8 / scale, 0, Math.PI * 2);
          ctx.fill();
          ctx.strokeStyle = this._rgba(color, 0.5);
          for (let i = 0; i < 2; i += 1) {
            ctx.beginPath();
            ctx.arc(destination.x + (i === 0 ? -4 : 4) / scale, destination.y + (i === 0 ? -2 : 2) / scale, 4.2 / scale, 0.3, Math.PI * 1.4);
            ctx.stroke();
          }
          break;
        }
        case "relic": {
          ctx.strokeStyle = this._rgba(color, 0.9);
          ctx.lineWidth = 0.9 / scale;
          ctx.beginPath();
          ctx.moveTo(destination.x, destination.y - 5.5 / scale);
          ctx.lineTo(destination.x + 5 / scale, destination.y);
          ctx.lineTo(destination.x, destination.y + 5.5 / scale);
          ctx.lineTo(destination.x - 5 / scale, destination.y);
          ctx.closePath();
          ctx.stroke();
          ctx.fillStyle = this._rgba(color, 0.8);
          ctx.beginPath();
          ctx.arc(destination.x, destination.y, 1.2 / scale, 0, Math.PI * 2);
          ctx.fill();
          break;
        }
        case "danger": {
          ctx.strokeStyle = this._rgba(color, 0.82);
          ctx.lineWidth = 0.9 / scale;
          ctx.setLineDash([2 / scale, 4 / scale]);
          ctx.beginPath();
          ctx.arc(destination.x, destination.y, 7 / scale, 0, Math.PI * 2);
          ctx.stroke();
          ctx.setLineDash([]);
          ctx.fillStyle = this._rgba(color, 0.9);
          ctx.beginPath();
          ctx.arc(destination.x, destination.y, 1.5 / scale, 0, Math.PI * 2);
          ctx.fill();
          break;
        }
        default:
          break;
      }

      ctx.restore();
    }

    _drawTicks(x, y, outer, inner, color) {
      ctx.save();
      ctx.strokeStyle = color;
      ctx.lineWidth = 0.8 / this._scale();
      for (let i = 0; i < 4; i += 1) {
        const angle = i * Math.PI / 2;
        ctx.beginPath();
        ctx.moveTo(x + Math.cos(angle) * outer, y + Math.sin(angle) * outer);
        ctx.lineTo(x + Math.cos(angle) * (outer + inner), y + Math.sin(angle) * (outer + inner));
        ctx.stroke();
      }
      ctx.restore();
    }

    _drawLabels() {
      const filtered = this._filtered();
      const selectedSet = new Set([this.selected, this.hovered].filter(Boolean));
      const occupied = [];
      const viewportPadding = 16;

      const labels = filtered
        .filter((destination) => this._isVisible(destination))
        .map((destination) => {
          const screen = this._worldToScreen(destination.x, destination.y);
          return { destination, screen };
        })
        .sort((a, b) => {
          const aSelected = selectedSet.has(a.destination.id) ? -1 : 0;
          const bSelected = selectedSet.has(b.destination.id) ? -1 : 0;
          return aSelected - bSelected;
        });

      labels.forEach(({ destination, screen }) => {
        const selected = destination.id === this.selected;
        if (destination.minor && !selected && this.camera.zoom < 1.45) return;
        ctx.font = `${selected ? 500 : 400} 10px "Instrument Sans", "PingFang SC", "Noto Sans SC", sans-serif`;
        const width = ctx.measureText(destination.name).width;
        const labelX = Math.min(this.width - viewportPadding - width, Math.max(viewportPadding, screen.x + 12));
        const labelY = Math.min(this.height - 26, Math.max(22, screen.y - 10));
        const rect = { x: labelX - 2, y: labelY - 10, w: width + 8, h: 25 };

        if (
          !selected &&
          (screen.x < 12 ||
            screen.x > this.width - 12 ||
            screen.y < 12 ||
            screen.y > this.height - 12 ||
            occupied.some((other) => this._overlap(rect, other)))
        ) {
          return;
        }

        occupied.push(rect);
        ctx.font = `${selected ? 500 : 400} 10px "Instrument Sans", "PingFang SC", "Noto Sans SC", sans-serif`;
        ctx.fillStyle = selected ? "rgba(241, 248, 249, 0.95)" : "rgba(198, 214, 219, 0.58)";
        ctx.textBaseline = "alphabetic";
        ctx.fillText(destination.name, labelX, labelY);

        ctx.font = "7px 'IBM Plex Mono', monospace";
        ctx.fillStyle = selected ? "rgba(188, 220, 230, 0.7)" : "rgba(159, 185, 194, 0.33)";
        ctx.fillText(destination.code, labelX, labelY + 10);
      });

    }

    _drawScale() {
      const barWidth = 44;
      const x = 20;
      const y = this.height - 22;
      ctx.strokeStyle = "rgba(206, 227, 233, 0.28)";
      ctx.lineWidth = 0.7;
      ctx.beginPath();
      ctx.moveTo(x, y);
      ctx.lineTo(x + barWidth, y);
      ctx.moveTo(x, y - 3);
      ctx.lineTo(x, y + 3);
      ctx.moveTo(x + barWidth, y - 3);
      ctx.lineTo(x + barWidth, y + 3);
      ctx.stroke();
      ctx.font = "7px 'IBM Plex Mono', monospace";
      ctx.fillStyle = "rgba(178, 202, 210, 0.4)";
      ctx.fillText(`${Math.round(40 / this.camera.zoom)} LY`, x + barWidth + 8, y + 3);
    }

    _startAnimation() {
      if (reduceMotion || this.frame || !this.visible) return;
      let last = 0;
      const loop = (timestamp) => {
        if (this.destroyed) return;
        if (!this.visible || document.hidden) {
          this.frame = null;
          return;
        }
        if (timestamp - last > 48) {
          this._draw(timestamp);
          last = timestamp;
        }
        this.frame = window.requestAnimationFrame(loop);
      };
      this.frame = window.requestAnimationFrame(loop);
    }

    _isVisible(destination) {
      const screen = this._worldToScreen(destination.x, destination.y);
      return screen.x > -40 && screen.x < this.width + 40 && screen.y > -24 && screen.y < this.height + 24;
    }

    _overlap(a, b) {
      return !(
        a.x + a.w < b.x ||
        b.x + b.w < a.x ||
        a.y + a.h < b.y ||
        b.y + b.h < a.y
      );
    }

    _rgba(hex, alpha) {
      const value = hex.replace("#", "");
      const bigint = parseInt(value.length === 3
        ? value.split("").map((char) => char + char).join("")
        : value, 16);
      const r = (bigint >> 16) & 255;
      const g = (bigint >> 8) & 255;
      const b = bigint & 255;
      return `rgba(${r}, ${g}, ${b}, ${alpha})`;
    }
  }

  new GalaxyMap();
})();
