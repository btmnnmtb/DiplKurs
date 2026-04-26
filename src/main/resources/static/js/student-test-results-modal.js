(function () {
    const openBtn = document.getElementById('openTestResultsBtn');
    const modal = document.getElementById('testResultsModal');
    const closeBtn = document.getElementById('closeTestResultsBtn');
    const attemptsList = document.getElementById('testAttemptsList');
    const answersBox = document.getElementById('testAnswersBox');

    if (!openBtn || !modal || !closeBtn || !attemptsList || !answersBox) {
        return;
    }

    if (typeof studentId === 'undefined' || !studentId) {
        return;
    }

    let attemptsLoaded = false;

    function escapeHtml(value) {
        return String(value || '')
            .replaceAll('&', '&amp;')
            .replaceAll('<', '&lt;')
            .replaceAll('>', '&gt;')
            .replaceAll('"', '&quot;')
            .replaceAll("'", '&#039;');
    }

    function formatDateTime(value) {
        if (!value) return '—';

        const date = new Date(value);
        if (Number.isNaN(date.getTime())) return value;

        const dd = String(date.getDate()).padStart(2, '0');
        const mm = String(date.getMonth() + 1).padStart(2, '0');
        const yyyy = date.getFullYear();
        const hh = String(date.getHours()).padStart(2, '0');
        const min = String(date.getMinutes()).padStart(2, '0');

        return `${dd}.${mm}.${yyyy} ${hh}:${min}`;
    }

    function openModal() {
        modal.classList.add('open');
        document.body.style.overflow = 'hidden';

        if (!attemptsLoaded) {
            loadAttempts();
        }
    }

    function closeModal() {
        modal.classList.remove('open');
        document.body.style.overflow = '';
    }

    async function loadAttempts() {
        attemptsList.innerHTML = '<div class="hint">Загрузка...</div>';

        try {
            const response = await fetch(`/psy/api/students/${studentId}/test-attempts`, {
                headers: { 'Accept': 'application/json' }
            });

            if (!response.ok) {
                throw new Error('Не удалось загрузить тесты');
            }

            const attempts = await response.json();
            attemptsLoaded = true;

            if (!Array.isArray(attempts) || attempts.length === 0) {
                attemptsList.innerHTML = '<div class="hint">У студента нет доступных завершённых тестов.</div>';
                answersBox.innerHTML = '<div class="hint">Ответы отсутствуют.</div>';
                return;
            }

            attemptsList.innerHTML = attempts.map(attempt => `
                <button type="button"
                        class="test-attempt-btn"
                        data-attempt-id="${escapeHtml(attempt.attemptId)}">
                    <span class="test-attempt-title">${escapeHtml(attempt.testTitle)}</span>
                    <span class="test-attempt-meta">
                        ${escapeHtml(formatDateTime(attempt.finishedAt))}
                    </span>
                    <span class="test-attempt-score">
                        Балл: ${attempt.totalScore !== null && attempt.totalScore !== undefined ? escapeHtml(attempt.totalScore) : '—'}
                    </span>
                </button>
            `).join('');

            attemptsList.querySelectorAll('.test-attempt-btn').forEach(btn => {
                btn.addEventListener('click', function () {
                    attemptsList.querySelectorAll('.test-attempt-btn')
                        .forEach(item => item.classList.remove('active'));

                    this.classList.add('active');
                    loadAnswers(this.dataset.attemptId);
                });
            });

        } catch (e) {
            console.error(e);
            attemptsList.innerHTML = `<div class="modal-error">Ошибка: ${escapeHtml(e.message)}</div>`;
        }
    }

    async function loadAnswers(attemptId) {
        answersBox.innerHTML = '<div class="hint">Загрузка ответов...</div>';

        try {
            const response = await fetch(`/psy/api/students/${studentId}/test-attempts/${attemptId}/answers`, {
                headers: { 'Accept': 'application/json' }
            });

            if (!response.ok) {
                throw new Error('Не удалось загрузить ответы');
            }

            const data = await response.json();
            const attempt = data.attempt || {};
            const answers = data.answers || [];

            let html = `
                <div class="test-answer-head">
                    <div class="test-answer-title">${escapeHtml(attempt.testTitle)}</div>
                    <div class="test-answer-meta">
                        Завершён: ${escapeHtml(formatDateTime(attempt.finishedAt))}
                    </div>
                    <div class="test-answer-meta">
                        Итоговый балл: ${attempt.totalScore !== null && attempt.totalScore !== undefined ? escapeHtml(attempt.totalScore) : '—'}
                    </div>
                </div>
            `;

            if (!answers.length) {
                html += '<div class="hint">Ответы по этой попытке не найдены.</div>';
            } else {
                html += answers.map(answer => `
                    <div class="test-answer-item">
                        <div class="test-question">
                            ${escapeHtml(answer.position)}. ${escapeHtml(answer.questionText)}
                        </div>
                        <div class="test-answer">
                            ${escapeHtml(answer.answerText)}
                        </div>
                    </div>
                `).join('');
            }

            answersBox.innerHTML = html;

        } catch (e) {
            console.error(e);
            answersBox.innerHTML = `<div class="modal-error">Ошибка: ${escapeHtml(e.message)}</div>`;
        }
    }

    openBtn.addEventListener('click', openModal);
    closeBtn.addEventListener('click', closeModal);

    modal.addEventListener('click', function (e) {
        if (e.target === modal) {
            closeModal();
        }
    });

    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape' && modal.classList.contains('open')) {
            closeModal();
        }
    });
})();