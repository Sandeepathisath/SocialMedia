document.addEventListener("DOMContentLoaded", function() {
    const searchInput = document.getElementById('globalSearchInput');
    const dropdown = document.getElementById('search-suggestions-dropdown');

    if (searchInput) {
        searchInput.addEventListener('input', function(e) {
            const query = e.target.value;
            const queryLower = query.toLowerCase();

            // 1. Filter feed posts by author name
            const posts = document.querySelectorAll('.feed-post-card');
            posts.forEach(post => {
                const firstParagraph = post.querySelector('p');
                if (firstParagraph && firstParagraph.textContent === 'No post has been published') {
                    return;
                }
                const authorElement = post.querySelector('.author-name');
                if (authorElement) {
                    const authorName = authorElement.textContent.toLowerCase();
                    if (authorName.includes(queryLower)) {
                        post.style.display = '';
                    } else {
                        post.style.display = 'none';
                    }
                }
            });

            // 2. Filter network suggestion cards by user name
            const userCards = document.querySelectorAll('.user-card');
            userCards.forEach(card => {
                const nameElement = card.querySelector('h3');
                if (nameElement) {
                    const userName = nameElement.textContent.toLowerCase();
                    if (userName.includes(queryLower)) {
                        card.style.display = '';
                    } else {
                        card.style.display = 'none';
                    }
                }
            });

            // 3. Dynamic search suggestions dropdown (autocomplete from database)
            if (!dropdown) return;
            if (query.trim().length < 1) {
                dropdown.innerHTML = '';
                dropdown.style.display = 'none';
                return;
            }

            fetch('/api/users/search?query=' + encodeURIComponent(query.trim()))
                .then(response => response.json())
                .then(users => {
                    dropdown.innerHTML = '';
                    if (users.length === 0) {
                        dropdown.innerHTML = '<div class="no-suggestions-item">No professionals found</div>';
                    } else {
                        users.forEach(user => {
                            const item = document.createElement('div');
                            item.className = 'suggestion-item';
                            item.innerHTML = `
                                <img src="${user.profilePicPath}" class="suggestion-avatar" alt="Avatar">
                                <div class="suggestion-info">
                                    <span class="suggestion-name">${user.name}</span>
                                    <span class="suggestion-email">${user.email}</span>
                                </div>
                                <button class="suggestion-connect-btn" style="margin-left: auto; background-color: #e6f2ff; color: #0066cc; border: none; padding: 6px 12px; border-radius: 4px; font-size: 12px; font-weight: 600; cursor: pointer;">Connect</button>
                            `;
                            
                            // Prevent click propagation and submit connection form
                            const btn = item.querySelector('.suggestion-connect-btn');
                            btn.addEventListener('click', function(event) {
                                event.stopPropagation();
                                const form = document.createElement('form');
                                form.method = 'POST';
                                form.action = '/network/request/' + user.id;
                                document.body.appendChild(form);
                                form.submit();
                            });

                            // Redirect suggestion item click
                            item.addEventListener('click', function() {
                                window.location.href = '/network';
                            });

                            dropdown.appendChild(item);
                        });
                    }
                    dropdown.style.display = 'block';
                })
                .catch(err => console.error('Error fetching suggestions:', err));
        });

        // Hide dropdown when clicking outside
        document.addEventListener('click', function(event) {
            if (dropdown && !searchInput.contains(event.target) && !dropdown.contains(event.target)) {
                dropdown.style.display = 'none';
            }
        });

        // Show dropdown again when search input is focused
        searchInput.addEventListener('focus', function() {
            if (dropdown && searchInput.value.trim().length >= 1) {
                dropdown.style.display = 'block';
            }
        });
    }
});
