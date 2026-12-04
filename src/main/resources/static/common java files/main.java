document.addEventListener("DOMContentLoaded", function() {
    const searchInput = document.getElementById('globalSearchInput');
    if (searchInput) {
        searchInput.addEventListener('input', function(e) {
            const query = e.target.value.toLowerCase();
            const posts = document.querySelectorAll('.feed-post-card');

            posts.forEach(post => {
                const firstParagraph = post.querySelector('p');
            if (firstParagraph && firstParagraph.textContent === 'No post has been published') {
                return;
            }
                const textContent = post.textContent.toLowerCase();
            if (textContent.includes(query)) {
                post.style.display = '';
            } else {
                post.style.display = 'none';
            }
            });
        });
    }
});
