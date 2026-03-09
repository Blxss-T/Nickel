(function() {
    var toast = document.getElementById('toast');
    if (!toast) {
        return;
    }

    requestAnimationFrame(function() {
        toast.classList.add('toast-visible');
    });

    window.setTimeout(function() {
        toast.classList.remove('toast-visible');
        window.setTimeout(function() {
            if (toast.parentNode) {
                toast.parentNode.removeChild(toast);
            }
        }, 300);
    }, 4000);
})();
