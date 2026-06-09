document.addEventListener('DOMContentLoaded', () => {
  const searchInput  = document.getElementById('search');
  const searchButton = document.getElementById('searchBtn');
  const results      = document.getElementById('results');
  const info         = document.getElementById('selectedInfo');
  const error        = document.getElementById('error');
  const submitBtn    = document.getElementById('submitBtn');
  const hiddenInput  = document.getElementById('selectedUser');

  if (!searchButton || !searchInput || !results) {
    console.warn('Ein oder mehrere Elemente für die Suche fehlen');
    return;
  }

  function renderUsers(usernames) {
    results.innerHTML = '';

    if (usernames.length === 0) {
      results.innerHTML = '<div style="padding:14px; color:#777;">Keine Benutzer gefunden</div>';
      return;
    }

    usernames.forEach(name => {
      const row = document.createElement('div');
      row.className = 'user';
      row.textContent = name;

      row.addEventListener('click', () => {
        hiddenInput.value = name;
        info.textContent = `Ausgewählt: ${name}`;
        submitBtn.disabled = false;

        document.querySelectorAll('.user').forEach(el => el.classList.remove('selected'));
        row.classList.add('selected');
      });

      results.appendChild(row);
    });
  }

  function clearResults() {
    results.innerHTML = '';
    error.textContent = '';
    info.textContent = '';
    submitBtn.disabled = true;
    hiddenInput.value = '';
    document.querySelectorAll('.user').forEach(el => el.classList.remove('selected'));
  }

  (async function loadAllUsers() {
    try {
      results.innerHTML = '<div style="padding:14px;">Lade alle Benutzer …</div>';

      const response = await fetch('/users/all');
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`);
      }

      const allUsers = await response.json();
      renderUsers(allUsers);
    } catch (err) {
      error.textContent = 'Fehler beim Laden aller Benutzer: ' + err.message;
      results.innerHTML = '';
    }
  })();

  searchButton.addEventListener('click', async () => {
    const query = searchInput.value.trim();
    clearResults();

    if (query.length < 2) {
      error.textContent = 'Bitte mindestens 2 Zeichen eingeben';
      return;
    }

    try {
      results.innerHTML = '<div style="padding:14px;">Suche läuft …</div>';

      const response = await fetch(`/users/search?q=${encodeURIComponent(query)}`);
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`);
      }

      const foundUsers = await response.json();
      renderUsers(foundUsers);
    } catch (err) {
      error.textContent = 'Fehler bei der Suche: ' + err.message;
      results.innerHTML = '';
    }
  });
});