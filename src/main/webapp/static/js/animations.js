(function() {
    var animated = document.querySelectorAll('.card, .hero-title, .hero-subtitle');
    animated.forEach(function(node, index) {
        node.style.animationDelay = (index * 0.05) + 's';
    });
})();
