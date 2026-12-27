// Animasi muncul halus saat bagian masuk layar. Tanpa ini pun halaman tetap utuh.
(function () {
  var elemen = document.querySelectorAll(".bagian, .unggul li, .galeri figure");
  if (!("IntersectionObserver" in window) ||
      window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
    return;
  }
  var pengamat = new IntersectionObserver(function (entri) {
    entri.forEach(function (e) {
      if (e.isIntersecting) {
        e.target.classList.add("terlihat");
        pengamat.unobserve(e.target);
      }
    });
  }, { threshold: 0.08 });
  elemen.forEach(function (el) {
    el.classList.add("muncul");
    pengamat.observe(el);
  });
})();
