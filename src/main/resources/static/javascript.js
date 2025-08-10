const API_BASE_URL = 'http://localhost:8080/api';
console.log("JavaScript chargé !");
let movies = [];
let halls = [];
let sessions = [];

// Initialisation
$(document).ready(() => {
    loadData();
    setupEventListeners();
});

function setupEventListeners() {
    // Navigation
    $('.nav-link').on('click', function (e) {
        e.preventDefault();
        const section = $(this).data('section');
        $('.nav-link').removeClass('active');
        $(this).addClass('active');
        $('.section').hide();
        $(`#${section}`).show();
        $('#section-title').text($(this).find('p').text());
    });

    // Forms
    $('#movie-form').on('submit', saveMovie);
    $('#hall-form').on('submit', saveHall);
    $('#session-form').on('submit', saveSession);

    // Reset forms on modal close
    $('.modal').on('hidden.bs.modal', function () {
        $(this).find('form').trigger('reset');
        $('#movie-id, #hall-id').val('');
        // Nettoyer les données stockées pour les séances
        $(this).removeData(['originalMovieId', 'originalHallId', 'originalDate']);
    });
}

// Data Loading
async function loadData() {
    try {
        const [moviesData, hallsData, sessionsData] = await Promise.all([
            fetch(`${API_BASE_URL}/movies`).then(r => r.json()),
            fetch(`${API_BASE_URL}/halls`).then(r => r.json()),
            fetch(`${API_BASE_URL}/sessions`).then(r => r.json())
        ]);

        movies = moviesData;
        halls = hallsData;
        sessions = sessionsData;

        updateUI();
    } catch (error) {
        showError(error.message);
    }
}

// UI Updates
function updateUI() {
    updateMoviesTable();
    updateHallsTable();
    updateSessionsTable();
    updateSessionForm();
}

function updateMoviesTable() {
    const html = movies.map(movie => `
        <tr>
            <td>
                ${movie.posterFileName ?
        `<img src="/api/movies/poster/${movie.posterFileName}"
                         class="movie-poster"
                         alt="Poster de ${movie.name}"
                         onerror="this.src='/api/movies/poster/no-image.jpg'">` :
        '<img src="/api/movies/poster/no-image.jpg" class="movie-poster" alt="No poster">'
    }
            </td>
            <td>${movie.visa}</td>
            <td>${movie.name}</td>
            <td>${movie.duration}</td>
            <td>${formatDate(movie.releaseDate, false)}</td>
            <td>
                <button class="btn btn-info btn-sm" onclick="editMovie(${movie.visa})">
                    <i class="fas fa-edit"></i>
                </button>
                <button class="btn btn-danger btn-sm" onclick="deleteMovie(${movie.visa})">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        </tr>
    `).join('');
    $('#movies-list').html(html);
    $('<style>')
        .text(`
        .movie-poster {
            width: 80px;
            height: 120px;
            object-fit: contain;
            border-radius: 4px;
        }
        #movies-list td {
            vertical-align: middle;
        }
    `)
        .appendTo('head');
}

function updateHallsTable() {
    const html = halls.map(hall => `
        <tr>
            <td>${hall.id}</td>
            <td>${hall.name}</td>
            <td>${hall.sessions ? hall.sessions.length : 0}</td>
            <td>
                <button class="btn btn-info btn-sm" onclick="editHall(${hall.id})">
                    <i class="fas fa-edit"></i>
                </button>
                <button class="btn btn-danger btn-sm" onclick="deleteHall(${hall.id})">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        </tr>
    `).join('');
    $('#halls-list').html(html);
}

function updateSessionsTable() {
    const html = sessions.map(session => {
        const movie = movies.find(m => m.visa === session.movieId);
        const hall = halls.find(h => h.id === session.hallId);
        return `
            <tr>
                <td>${movie ? movie.name : 'N/A'}</td>
                <td>${hall ? hall.name : 'N/A'}</td>
                <td>${formatDate(session.date, true)}</td>
                <td>
                    <button class="btn btn-info btn-sm" onclick="editSession('${session.movieId}','${session.hallId}','${session.date}')">
                        <i class="fas fa-edit"></i>
                    </button>
                    <button class="btn btn-danger btn-sm" onclick="deleteSession('${session.movieId}','${session.hallId}','${session.date}')">
                        <i class="fas fa-trash"></i>
                    </button>
                </td>
            </tr>
        `;
    }).join('');
    $('#sessions-list').html(html);
}

function editSession(movieId, hallId, date) {
    // Trouver la séance correspondante
    const session = sessions.find(s =>
        s.movieId == movieId &&
        s.hallId == hallId &&
        s.date === date
    );

    if (!session) return;

    // Pré-remplir le formulaire
    $('#session-movie').val(session.movieId);
    $('#session-hall').val(session.hallId);

    // Formater la date pour l'input datetime-local
    const sessionDate = new Date(session.date);
    const formattedDate = sessionDate.toISOString().slice(0, 16); // Format YYYY-MM-DDTHH:mm
    $('#session-date').val(formattedDate);

    // Stocker les identifiants originaux pour la mise à jour
    $('#modal-session').data({
        originalMovieId: movieId,
        originalHallId: hallId,
        originalDate: date
    });

    $('#modal-session').modal('show');
}

function formatDate(dateString) {
    if (!dateString) return 'N/A';
    return new Date(dateString).toLocaleString('fr-FR', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
}

async function saveMovie(e) {
    e.preventDefault();
    const formData = new FormData();
    const movieId = $('#movie-id').val();

    // Création de l'objet movie
    const movieData = {
        visa: movieId ? parseInt(movieId) : null,  // Inclure le visa pour la mise à jour
        name: $('#movie-name').val(),
        duration: $('#movie-duration').val(),
        releaseDate: $('#movie-release-date').val(),
        synopsis: $('#movie-synopsis').val()
    };

    // Ajout de l'objet movie en tant que JSON string
    formData.append('movie', new Blob([JSON.stringify(movieData)], {
        type: 'application/json'
    }));

    // Ajout du fichier poster
    const posterFile = $('#movie-poster')[0].files[0];
    if (posterFile) {
        formData.append('poster', posterFile);
    }

    try {
        const response = await fetch(
            `${API_BASE_URL}/movies${movieId ? `/${movieId}` : ''}`,
            {
                method: movieId ? 'PUT' : 'POST',
                body: formData
            }
        );

        if (!response.ok) {
            const error = await response.text();
            throw new Error(error);
        }

        $('#modal-movie').modal('hide');
        loadData();
    } catch (error) {
        showError(error.message);
    }
}

function editMovie(visa) {
    const movie = movies.find(m => m.visa === visa);
    if (!movie) return;

    $('#movie-id').val(movie.visa);
    $('#movie-name').val(movie.name);
    $('#movie-duration').val(movie.duration);
    $('#movie-release-date').val(movie.releaseDate.split('T')[0]);
    $('#movie-synopsis').val(movie.synopsis);
    $('#modal-movie').modal('show');
}

// Dans updateSessionForm(), modifier la création des options
function updateSessionForm() {
    const movieSelect = $('#session-movie');
    const hallSelect = $('#session-hall');

    movieSelect.html(movies.map(movie =>
        `<option value="${movie.visa}">${movie.name}</option>`
    ).join(''));

    hallSelect.html(halls.map(hall =>
        `<option value="${hall.id}">${hall.name}</option>`
    ).join(''));
}
async function deleteMovie(id) {
    if (!confirm('Êtes-vous sûr de vouloir supprimer ce film ?')) return;

    try {
        const response = await fetch(`${API_BASE_URL}/movies/${id}`, {
            method: 'DELETE'
        });

        if (!response.ok) {
            const error = await response.text();
            throw new Error(error);
        }

        loadData();
    } catch (error) {
        showError(error.message);
    }
}

// Gestion des salles
async function saveHall(e) {
    e.preventDefault();
    const hallData = {
        name: $('#hall-name').val()
    };

    const hallId = $('#hall-id').val();
    try {
        const response = await fetch(
            `${API_BASE_URL}/halls${hallId ? `/${hallId}` : ''}`,
            {
                method: hallId ? 'PUT' : 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify(hallData)
            }
        );

        if (!response.ok) {
            const error = await response.text();
            throw new Error(error);
        }

        $('#modal-hall').modal('hide');
        loadData();
    } catch (error) {
        showError(error.message);
    }
}

function editHall(id) {
    const hall = halls.find(h => h.id === id);
    if (!hall) return;

    $('#hall-id').val(hall.id);
    $('#hall-name').val(hall.name);
    $('#modal-hall').modal('show');
}

async function deleteHall(id) {
    if (!confirm('Êtes-vous sûr de vouloir supprimer cette salle ?')) return;

    try {
        const response = await fetch(`${API_BASE_URL}/halls/${id}`, {
            method: 'DELETE'
        });

        if (!response.ok) {
            const error = await response.text();
            throw new Error(error);
        }

        loadData();
    } catch (error) {
        showError(error.message);
    }
}

async function saveSession(e) {
    e.preventDefault();
    const modal = $('#modal-session');
    const originalMovieId = modal.data('originalMovieId');
    const originalHallId = modal.data('originalHallId');
    const originalDate = modal.data('originalDate');

    // Récupérer la date du champ input et la formater correctement
    const inputDate = new Date($('#session-date').val());

    const sessionData = {
        movieId: $('#session-movie').val(),
        hallId: $('#session-hall').val(),
        dateStr: formatDateForBackend(inputDate) // Format dd-MM-yyyy-HH:mm
    };

    try {
        let url = `${API_BASE_URL}/sessions`;
        let method = 'POST';

        // Si on a des données originales, c'est une mise à jour
        if (originalMovieId && originalHallId && originalDate) {
            const originalDateFormatted = formatDateForBackend(new Date(originalDate));
            url = `${API_BASE_URL}/sessions/${originalMovieId}/${originalHallId}/${encodeURIComponent(originalDateFormatted)}`;
            method = 'PUT';
        }

        const response = await fetch(url, {
            method: method,
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(sessionData)
        });

        if (!response.ok) {
            const error = await response.text();
            throw new Error(error);
        }

        $('#modal-session').modal('hide');
        // Réinitialiser les données stockées
        modal.removeData(['originalMovieId', 'originalHallId', 'originalDate']);
        loadData();
    } catch (error) {
        showError(error.message);
    }
}

async function deleteSession(movieId, hallId, date) {
    if (!confirm('Êtes-vous sûr de vouloir supprimer cette séance ?')) return;

    try {
        const sessionDate = new Date(date);
        const formattedDate = formatDateForBackend(sessionDate);
        const response = await fetch(
            `${API_BASE_URL}/sessions/${movieId}/${hallId}/${encodeURIComponent(formattedDate)}`,
            {method: 'DELETE'}
        );

        if (!response.ok) {
            const error = await response.text();
            throw new Error(error);
        }

        loadData();
    } catch (error) {
        showError(error.message);
    }
}

function showError(message) {
    $('#error-message').text(message);
    $('#error-alert').fadeIn().addClass('show');
    setTimeout(() => {
        $('#error-alert').fadeOut().removeClass('show');
    }, 5000);
}

// Gestionnaire pour la prévisualisation du poster
$('#movie-poster').on('change', function (e) {
    const file = e.target.files[0];
    if (file) {
        const reader = new FileReader();
        reader.onload = function (e) {
            $('#poster-preview').attr('src', e.target.result);
            $('#poster-preview-container').show();
        };
        reader.readAsDataURL(file);
        // Met à jour le label avec le nom du fichier
        $(this).next('.custom-file-label').html(file.name);
    } else {
        $('#poster-preview-container').hide();
    }
});

function formatDate(dateString, includeTime = true) {
    if (!dateString) return 'N/A';

    const options = {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit'
    };

    if (includeTime) {
        options.hour = '2-digit';
        options.minute = '2-digit';
    }

    return new Date(dateString).toLocaleString('fr-FR', options);
}

function validateSessionDate(date) {
    if (!date) return false;
    const inputDate = new Date(date);
    return !isNaN(inputDate.getTime()) && inputDate > new Date();
}

// Ajouter un écouteur d'événements pour le champ de date
$('#session-date').on('change', function() {
    const isValid = validateSessionDate(this.value);
    $(this).toggleClass('is-invalid', !isValid);
    $('#session-save-btn').prop('disabled', !isValid);
});

function formatDateForBackend(date) {
    const d = new Date(date);
    const pad = (num) => String(num).padStart(2, '0');

    const day = pad(d.getDate());
    const month = pad(d.getMonth() + 1);
    const year = d.getFullYear();
    const hours = pad(d.getHours());
    const minutes = pad(d.getMinutes());

    return `${day}-${month}-${year}-${hours}:${minutes}`;
}