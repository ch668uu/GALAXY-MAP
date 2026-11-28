(function () {
  "use strict";

  const doc = document;
  const root = doc.documentElement;
  const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  const config = window.GALAXY_MAP_CONFIG || {};

  /* -----------------------------------------------------------------------
     Central build metadata / real APK download
     ----------------------------------------------------------------------- */

  function hydrateSiteConfig() {
    const bindings = {
      "[data-site-version]": config.version,
      "[data-site-release]": config.release,
      "[data-site-year]": config.releaseYear,
      "[data-site-updated]": config.updated,
      "[data-site-size]": config.fileSize,
      "[data-site-android]": config.android,
      "[data-site-package]": config.packageName,
      "[data-site-hash]": config.sha256
    };

    Object.entries(bindings).forEach(([selector, value]) => {
      if (!value) return;
      doc.querySelectorAll(selector).forEach((element) => {
        element.textContent = value;
      });
    });

    doc.querySelectorAll("[data-download-link]").forEach((link) => {
      if (config.apkHref) link.setAttribute("href", config.apkHref);
      if (config.apkFileName) link.setAttribute("download", config.apkFileName);
    });
  }

  /* -----------------------------------------------------------------------
     Header / mobile navigation
     ----------------------------------------------------------------------- */

  const header = doc.querySelector("[data-header]");
  const menuToggle = doc.querySelector("[data-menu-toggle]");
  const mobileNav = doc.querySelector("[data-mobile-nav]");
  let previousFocus = null;

  function setScrolledState() {
    if (!header) return;
    header.classList.toggle("is-scrolled", window.scrollY > 20);
  }

  function getMenuFocusables() {
    if (!mobileNav) return [];
    return [menuToggle, ...mobileNav.querySelectorAll("a")].filter((element) => {
      return element instanceof HTMLElement && element.offsetParent !== null;
    });
  }

  function closeMenu(returnFocus) {
    if (!header || !menuToggle) return;
    header.classList.remove("is-menu-open");
    doc.body.classList.remove("menu-open");
    menuToggle.setAttribute("aria-expanded", "false");
    menuToggle.setAttribute("aria-label", "打开导航菜单");
    if (returnFocus && previousFocus instanceof HTMLElement) {
      previousFocus.focus();
    }
  }

  function openMenu() {
    if (!header || !menuToggle) return;
    previousFocus = doc.activeElement;
    header.classList.add("is-menu-open");
    doc.body.classList.add("menu-open");
    menuToggle.setAttribute("aria-expanded", "true");
    menuToggle.setAttribute("aria-label", "关闭导航菜单");
    const firstLink = mobileNav && mobileNav.querySelector("a");
    if (firstLink) {
      window.setTimeout(() => firstLink.focus(), 80);
    }
  }

  if (menuToggle) {
    menuToggle.addEventListener("click", () => {
      const isOpen = header.classList.contains("is-menu-open");
      if (isOpen) closeMenu(true);
      else openMenu();
    });
  }

  if (mobileNav) {
    mobileNav.querySelectorAll("a").forEach((link) => {
      link.addEventListener("click", () => closeMenu(false));
    });
  }

  doc.addEventListener("keydown", (event) => {
    if (!header || !header.classList.contains("is-menu-open")) return;

    if (event.key === "Escape") {
      closeMenu(true);
      return;
    }

    if (event.key !== "Tab" || !mobileNav) return;
    const focusables = getMenuFocusables();
    if (!focusables.length) return;
    const first = focusables[0];
    const last = focusables[focusables.length - 1];

    if (event.shiftKey && doc.activeElement === first) {
      event.preventDefault();
      last.focus();
    } else if (!event.shiftKey && doc.activeElement === last) {
      event.preventDefault();
      first.focus();
    }
  });

  window.addEventListener("resize", () => {
    if (window.innerWidth > 900 && header && header.classList.contains("is-menu-open")) {
      closeMenu(false);
    }
  }, { passive: true });

  setScrolledState();
  window.addEventListener("scroll", setScrolledState, { passive: true });

  /* -----------------------------------------------------------------------
     Section reveal
     ----------------------------------------------------------------------- */

  const revealItems = Array.from(doc.querySelectorAll("[data-reveal]"));

  if (reduceMotion || !("IntersectionObserver" in window)) {
    revealItems.forEach((item) => item.classList.add("is-visible"));
  } else {
    const revealObserver = new IntersectionObserver((entries, observer) => {
      entries.forEach((entry) => {
        if (!entry.isIntersecting) return;
        entry.target.classList.add("is-visible");
        observer.unobserve(entry.target);
      });
    }, {
      threshold: 0.1,
      rootMargin: "0px 0px -6% 0px"
    });

    revealItems.forEach((item, index) => {
      // A restrained stagger for adjacent editorial blocks.
      item.style.transitionDelay = `${Math.min(index % 4, 3) * 45}ms`;
      revealObserver.observe(item);
    });
  }

  /* -----------------------------------------------------------------------
     Active nav state
     ----------------------------------------------------------------------- */

  const sectionIds = ["product", "map", "features", "about", "download"];
  const navLinks = Array.from(doc.querySelectorAll(".primary-nav a"));

  if ("IntersectionObserver" in window && navLinks.length) {
    const sections = sectionIds
      .map((id) => doc.getElementById(id))
      .filter(Boolean);

    const updateActiveNav = (id) => {
      navLinks.forEach((link) => {
        const isActive = link.getAttribute("href") === `#${id}`;
        link.classList.toggle("is-active", isActive);
        if (isActive) link.setAttribute("aria-current", "location");
        else link.removeAttribute("aria-current");
      });
    };

    const navObserver = new IntersectionObserver((entries) => {
      const visible = entries
        .filter((entry) => entry.isIntersecting)
        .sort((a, b) => b.intersectionRatio - a.intersectionRatio)[0];
      if (visible) updateActiveNav(visible.target.id);
    }, {
      threshold: [0.12, 0.35, 0.6],
      rootMargin: "-20% 0px -60% 0px"
    });

    sections.forEach((section) => navObserver.observe(section));
  }

  /* -----------------------------------------------------------------------
     Subtle parallax (only where it supports scale)
     ----------------------------------------------------------------------- */

  const parallaxItems = Array.from(doc.querySelectorAll("[data-parallax]"));
  let parallaxFrame = 0;

  function updateParallax() {
    parallaxFrame = 0;
    if (reduceMotion || window.innerWidth < 760) {
      parallaxItems.forEach((item) => { item.style.transform = ""; });
      return;
    }
    const y = window.scrollY;
    parallaxItems.forEach((item) => {
      const factor = Number(item.dataset.parallax || 0.1);
      item.style.transform = `translate3d(0, ${y * factor}px, 0)`;
    });
  }

  function requestParallax() {
    if (!parallaxItems.length || parallaxFrame) return;
    parallaxFrame = window.requestAnimationFrame(updateParallax);
  }

  window.addEventListener("scroll", requestParallax, { passive: true });
  window.addEventListener("resize", requestParallax, { passive: true });
  requestParallax();

  /* -----------------------------------------------------------------------
     Interface gallery
     ----------------------------------------------------------------------- */

  const gallery = doc.querySelector("[data-gallery-track]");
  const galleryPrev = doc.querySelector("[data-gallery-prev]");
  const galleryNext = doc.querySelector("[data-gallery-next]");

  function galleryStep() {
    if (!gallery) return 320;
    const firstCard = gallery.querySelector(".screen-card");
    if (!firstCard) return 320;
    return firstCard.getBoundingClientRect().width + 32;
  }

  function updateGalleryButtons() {
    if (!gallery) return;
    const maxScroll = gallery.scrollWidth - gallery.clientWidth - 2;
    if (galleryPrev) galleryPrev.disabled = gallery.scrollLeft <= 2;
    if (galleryNext) galleryNext.disabled = gallery.scrollLeft >= maxScroll;
  }

  if (gallery) {
    if (galleryPrev) {
      galleryPrev.addEventListener("click", () => {
        gallery.scrollBy({ left: -galleryStep(), behavior: reduceMotion ? "auto" : "smooth" });
      });
    }
    if (galleryNext) {
      galleryNext.addEventListener("click", () => {
        gallery.scrollBy({ left: galleryStep(), behavior: reduceMotion ? "auto" : "smooth" });
      });
    }

    gallery.addEventListener("scroll", updateGalleryButtons, { passive: true });
    window.addEventListener("resize", updateGalleryButtons, { passive: true });
    updateGalleryButtons();

    gallery.setAttribute("tabindex", "0");
    gallery.addEventListener("keydown", (event) => {
      if (event.key !== "ArrowRight" && event.key !== "ArrowLeft") return;
      event.preventDefault();
      gallery.scrollBy({
        left: event.key === "ArrowRight" ? galleryStep() : -galleryStep(),
        behavior: reduceMotion ? "auto" : "smooth"
      });
    });

    // Mouse drag is a convenience only. Touch keeps native scroll behaviour.
    let dragStartX = 0;
    let dragStartScroll = 0;
    let mouseDragging = false;

    gallery.addEventListener("pointerdown", (event) => {
      if (event.pointerType === "touch") return;
      mouseDragging = true;
      dragStartX = event.clientX;
      dragStartScroll = gallery.scrollLeft;
      gallery.setPointerCapture?.(event.pointerId);
      gallery.classList.add("is-dragging");
    });

    gallery.addEventListener("pointermove", (event) => {
      if (!mouseDragging) return;
      const distance = event.clientX - dragStartX;
      gallery.scrollLeft = dragStartScroll - distance;
    });

    function endGalleryDrag() {
      mouseDragging = false;
      gallery.classList.remove("is-dragging");
      updateGalleryButtons();
    }

    gallery.addEventListener("pointerup", endGalleryDrag);
    gallery.addEventListener("pointercancel", endGalleryDrag);
    gallery.addEventListener("pointerleave", () => {
      if (mouseDragging) endGalleryDrag();
    });
  }

  /* -----------------------------------------------------------------------
     Checksum copying
     ----------------------------------------------------------------------- */

  const copyButton = doc.querySelector("[data-copy-hash]");
  const copyStatus = doc.querySelector("[data-copy-status]");
  const copyLabel = doc.querySelector("[data-copy-label]");

  async function copyChecksum() {
    if (!config.sha256) return;
    try {
      if (navigator.clipboard && window.isSecureContext) {
        await navigator.clipboard.writeText(config.sha256);
      } else {
        const temporary = doc.createElement("textarea");
        temporary.value = config.sha256;
        temporary.setAttribute("readonly", "");
        temporary.style.position = "fixed";
        temporary.style.opacity = "0";
        doc.body.appendChild(temporary);
        temporary.select();
        doc.execCommand("copy");
        temporary.remove();
      }
      if (copyStatus) copyStatus.textContent = "校验值已复制到剪贴板。";
      if (copyLabel) copyLabel.textContent = "已复制";
      window.setTimeout(() => {
        if (copyStatus) copyStatus.textContent = "";
        if (copyLabel) copyLabel.textContent = "复制";
      }, 2600);
    } catch (error) {
      if (copyStatus) copyStatus.textContent = "无法自动复制，请手动选择上方校验值。";
    }
  }

  if (copyButton) copyButton.addEventListener("click", copyChecksum);

  hydrateSiteConfig();
})();
