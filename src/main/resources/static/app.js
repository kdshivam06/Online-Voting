/**
 * NexusVote - Online Voting System Frontend Logic
 */

document.addEventListener('DOMContentLoaded', () => {
    // Application State
    const state = {
        token: localStorage.getItem('nexus_token') || null,
        user: JSON.parse(localStorage.getItem('nexus_user') || 'null'),
        elections: [],
        selectedElection: null,
        selectedCandidateId: null,
        currentFilter: 'ALL',
        userVotedElections: new Set(JSON.parse(localStorage.getItem('nexus_voted_elections') || '[]'))
    };

    // DOM Elements
    const navLinks = document.querySelectorAll('.nav-link');
    const views = document.querySelectorAll('.content-view');
    const openAuthModalBtn = document.getElementById('openAuthModalBtn');
    const closeAuthModalBtn = document.getElementById('closeAuthModalBtn');
    const authModal = document.getElementById('authModal');
    const tabLogin = document.getElementById('tabLogin');
    const tabRegister = document.getElementById('tabRegister');
    const loginForm = document.getElementById('loginForm');
    const registerForm = document.getElementById('registerForm');

    const userProfileBadge = document.getElementById('userProfileBadge');
    const userNameDisplay = document.getElementById('userNameDisplay');
    const userRoleDisplay = document.getElementById('userRoleDisplay');
    const userAvatar = document.getElementById('userAvatar');
    const logoutBtn = document.getElementById('logoutBtn');
    const adminTabBtn = document.getElementById('adminTabBtn');

    const electionsGrid = document.getElementById('electionsGrid');
    const electionSearchInput = document.getElementById('electionSearchInput');
    const filterChips = document.querySelectorAll('.chip');

    const votingModal = document.getElementById('votingModal');
    const closeVotingModalBtn = document.getElementById('closeVotingModalBtn');
    const cancelVoteBtn = document.getElementById('cancelVoteBtn');
    const submitVoteBtn = document.getElementById('submitVoteBtn');
    const modalElectionTitle = document.getElementById('modalElectionTitle');
    const modalElectionDesc = document.getElementById('modalElectionDesc');
    const modalElectionStatus = document.getElementById('modalElectionStatus');
    const candidatesSelectionList = document.getElementById('candidatesSelectionList');
    const votedAlreadyAlert = document.getElementById('votedAlreadyAlert');

    const resultsElectionSelect = document.getElementById('resultsElectionSelect');
    const resultsDashboard = document.getElementById('resultsDashboard');
    const resultsPlaceholder = document.getElementById('resultsPlaceholder');
    const resultsContent = document.getElementById('resultsContent');
    const resultsElectionTitle = document.getElementById('resultsElectionTitle');
    const resultsElectionStatus = document.getElementById('resultsElectionStatus');
    const resultsTotalCount = document.getElementById('resultsTotalCount');
    const candidatesResultsList = document.getElementById('candidatesResultsList');
    const winnerBanner = document.getElementById('winnerBanner');
    const winnerName = document.getElementById('winnerName');
    const winnerParty = document.getElementById('winnerParty');
    const winnerVotes = document.getElementById('winnerVotes');
    const refreshResultsBtn = document.getElementById('refreshResultsBtn');

    const createElectionForm = document.getElementById('createElectionForm');
    const createCandidateForm = document.getElementById('createCandidateForm');
    const candidateElectionSelect = document.getElementById('candidateElectionSelect');
    const adminElectionsTableBody = document.getElementById('adminElectionsTableBody');
    const refreshAdminElectionsBtn = document.getElementById('refreshAdminElectionsBtn');

    const statElections = document.getElementById('statElections');
    const statTotalVotes = document.getElementById('statTotalVotes');

    // Initialize Application
    init();

    function init() {
        setupEventListeners();
        updateUserUI();
        loadElections();
    }

    // Navigation & View Switching
    function setupEventListeners() {
        navLinks.forEach(link => {
            link.addEventListener('click', (e) => {
                const targetViewId = link.getAttribute('data-target');
                switchView(targetViewId);
            });
        });

        // Filter chips
        filterChips.forEach(chip => {
            chip.addEventListener('click', () => {
                filterChips.forEach(c => c.classList.remove('active'));
                chip.classList.add('active');
                state.currentFilter = chip.getAttribute('data-filter');
                renderElections();
            });
        });

        // Search input
        if (electionSearchInput) {
            electionSearchInput.addEventListener('input', renderElections);
        }

        // Auth Modal Controls
        openAuthModalBtn.addEventListener('click', () => showAuthModal(true));
        closeAuthModalBtn.addEventListener('click', () => showAuthModal(false));
        authModal.addEventListener('click', (e) => {
            if (e.target === authModal) showAuthModal(false);
        });

        tabLogin.addEventListener('click', () => toggleAuthTabs('login'));
        tabRegister.addEventListener('click', () => toggleAuthTabs('register'));

        loginForm.addEventListener('submit', handleLogin);
        registerForm.addEventListener('submit', handleRegister);
        logoutBtn.addEventListener('click', handleLogout);

        // Voting Modal Controls
        closeVotingModalBtn.addEventListener('click', () => showVotingModal(false));
        cancelVoteBtn.addEventListener('click', () => showVotingModal(false));
        votingModal.addEventListener('click', (e) => {
            if (e.target === votingModal) showVotingModal(false);
        });
        submitVoteBtn.addEventListener('click', handleVoteSubmit);

        // Results View Select
        resultsElectionSelect.addEventListener('change', (e) => {
            const id = e.target.value;
            if (id) {
                loadElectionResults(id);
            } else {
                resultsPlaceholder.classList.remove('hidden');
                resultsContent.classList.add('hidden');
            }
        });

        refreshResultsBtn.addEventListener('click', () => {
            if (resultsElectionSelect.value) {
                loadElectionResults(resultsElectionSelect.value);
            }
        });

        // Admin Forms
        if (createElectionForm) {
            createElectionForm.addEventListener('submit', handleCreateElection);
        }
        if (createCandidateForm) {
            createCandidateForm.addEventListener('submit', handleCreateCandidate);
        }
        if (refreshAdminElectionsBtn) {
            refreshAdminElectionsBtn.addEventListener('click', loadElections);
        }
    }

    function switchView(viewId) {
        navLinks.forEach(link => {
            if (link.getAttribute('data-target') === viewId) {
                link.classList.add('active');
            } else {
                link.classList.remove('active');
            }
        });

        views.forEach(view => {
            if (view.id === viewId) {
                view.classList.add('active-view');
            } else {
                view.classList.remove('active-view');
            }
        });
    }

    function showAuthModal(show) {
        if (show) {
            authModal.classList.remove('hidden');
        } else {
            authModal.classList.add('hidden');
        }
    }

    function toggleAuthTabs(mode) {
        if (mode === 'login') {
            tabLogin.classList.add('active');
            tabRegister.classList.remove('active');
            loginForm.classList.remove('hidden');
            registerForm.classList.add('hidden');
        } else {
            tabRegister.classList.add('active');
            tabLogin.classList.remove('active');
            registerForm.classList.remove('hidden');
            loginForm.classList.add('hidden');
        }
    }

    function showVotingModal(show) {
        if (show) {
            votingModal.classList.remove('hidden');
        } else {
            votingModal.classList.add('hidden');
            state.selectedElection = null;
            state.selectedCandidateId = null;
        }
    }

    // Auth Handlers
    async function handleLogin(e) {
        e.preventDefault();
        const email = document.getElementById('loginEmail').value;
        const password = document.getElementById('loginPassword').value;

        try {
            const res = await fetch('/api/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ email, password })
            });

            if (!res.ok) {
                const err = await res.json().catch(() => ({}));
                throw new Error(err.message || 'Invalid credentials');
            }

            const data = await res.json();
            setSession(data);
            showToast('Welcome back, ' + data.name + '!', 'success');
            showAuthModal(false);
        } catch (err) {
            showToast(err.message, 'error');
        }
    }

    async function handleRegister(e) {
        e.preventDefault();
        const name = document.getElementById('regName').value;
        const email = document.getElementById('regEmail').value;
        const password = document.getElementById('regPassword').value;
        const role = document.getElementById('regRole').value;

        try {
            const res = await fetch('/api/auth/register', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ name, email, password, role })
            });

            if (!res.ok) {
                const err = await res.json().catch(() => ({}));
                throw new Error(err.message || 'Registration failed');
            }

            const data = await res.json();
            setSession(data);
            showToast('Account created successfully!', 'success');
            showAuthModal(false);
        } catch (err) {
            showToast(err.message, 'error');
        }
    }

    function setSession(data) {
        state.token = data.token;
        state.user = { email: data.email, name: data.name, role: data.role };
        localStorage.setItem('nexus_token', data.token);
        localStorage.setItem('nexus_user', JSON.stringify(state.user));
        updateUserUI();
        loadElections();
    }

    function handleLogout() {
        state.token = null;
        state.user = null;
        localStorage.removeItem('nexus_token');
        localStorage.removeItem('nexus_user');
        updateUserUI();
        showToast('Logged out successfully', 'info');
        switchView('electionsView');
        loadElections();
    }

    function updateUserUI() {
        if (state.user && state.token) {
            openAuthModalBtn.classList.add('hidden');
            userProfileBadge.classList.remove('hidden');
            userNameDisplay.textContent = state.user.name;
            userRoleDisplay.textContent = state.user.role;
            userAvatar.textContent = state.user.name.charAt(0).toUpperCase();

            if (state.user.role === 'ADMIN') {
                adminTabBtn.classList.remove('hidden');
            } else {
                adminTabBtn.classList.add('hidden');
            }
        } else {
            openAuthModalBtn.classList.remove('hidden');
            userProfileBadge.classList.add('hidden');
            adminTabBtn.classList.add('hidden');
        }
    }

    // Helper: Headers with Authorization
    function getAuthHeaders() {
        const headers = { 'Content-Type': 'application/json' };
        if (state.token) {
            headers['Authorization'] = `Bearer ${state.token}`;
        }
        return headers;
    }

    // API Data Loaders
    async function loadElections() {
        try {
            const res = await fetch('/api/elections', {
                headers: getAuthHeaders()
            });

            if (res.status === 401) {
                // Not authenticated yet
                state.elections = [];
                renderElections();
                updateDropdowns();
                return;
            }

            if (!res.ok) throw new Error('Failed to load elections');

            const data = await res.json();
            state.elections = data;
            statElections.textContent = data.filter(e => e.status === 'ACTIVE').length;

            renderElections();
            updateDropdowns();
            renderAdminTable();
        } catch (err) {
            console.warn('Load elections:', err.message);
        }
    }

    function renderElections() {
        electionsGrid.innerHTML = '';

        let filtered = state.elections;

        // Apply status filter
        if (state.currentFilter !== 'ALL') {
            filtered = filtered.filter(e => e.status === state.currentFilter);
        }

        // Apply search query
        const query = electionSearchInput.value.toLowerCase().trim();
        if (query) {
            filtered = filtered.filter(e =>
                e.title.toLowerCase().includes(query) ||
                (e.description && e.description.toLowerCase().includes(query))
            );
        }

        if (filtered.length === 0) {
            electionsGrid.innerHTML = `
                <div class="placeholder-state" style="grid-column: 1 / -1;">
                    <i class="fa-solid fa-folder-open placeholder-icon"></i>
                    <h3>No Elections Found</h3>
                    <p>There are no elections matching your current search filter.</p>
                </div>
            `;
            return;
        }

        filtered.forEach(e => {
            const card = document.createElement('div');
            card.className = 'card';

            const startDateStr = new Date(e.startTime).toLocaleString([], { dateStyle: 'short', timeStyle: 'short' });
            const endDateStr = new Date(e.endTime).toLocaleString([], { dateStyle: 'short', timeStyle: 'short' });
            const hasVoted = state.userVotedElections.has(e.id);

            card.innerHTML = `
                <div>
                    <div class="card-header">
                        <span class="status-badge ${e.status}">${e.status}</span>
                        ${hasVoted ? '<span class="badge-tag"><i class="fa-solid fa-check"></i> Voted</span>' : ''}
                    </div>
                    <h3 class="election-title">${escapeHtml(e.title)}</h3>
                    <p class="election-desc">${escapeHtml(e.description || 'No description provided.')}</p>
                </div>
                <div>
                    <div class="election-meta">
                        <div class="election-meta-item"><i class="fa-solid fa-calendar-play"></i> Starts: ${startDateStr}</div>
                        <div class="election-meta-item"><i class="fa-solid fa-calendar-check"></i> Ends: ${endDateStr}</div>
                    </div>
                    <div class="card-actions">
                        <button class="btn btn-primary btn-sm open-vote-btn" data-id="${e.id}"><i class="fa-solid fa-vote-yea"></i> ${hasVoted ? 'View Vote' : 'Vote Now'}</button>
                        <button class="btn btn-outline btn-sm open-results-btn" data-id="${e.id}"><i class="fa-solid fa-chart-simple"></i> Results</button>
                    </div>
                </div>
            `;

            electionsGrid.appendChild(card);
        });

        // Add event listeners to cards
        document.querySelectorAll('.open-vote-btn').forEach(btn => {
            btn.addEventListener('click', () => openVotingModal(btn.getAttribute('data-id')));
        });

        document.querySelectorAll('.open-results-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                const id = btn.getAttribute('data-id');
                switchView('resultsView');
                resultsElectionSelect.value = id;
                loadElectionResults(id);
            });
        });
    }

    function updateDropdowns() {
        // Results dropdown
        resultsElectionSelect.innerHTML = '<option value="">-- Choose Election --</option>';
        state.elections.forEach(e => {
            const opt = document.createElement('option');
            opt.value = e.id;
            opt.textContent = `${e.title} (${e.status})`;
            resultsElectionSelect.appendChild(opt);
        });

        // Admin candidate election select
        candidateElectionSelect.innerHTML = '<option value="">-- Select Election --</option>';
        state.elections.forEach(e => {
            const opt = document.createElement('option');
            opt.value = e.id;
            opt.textContent = `${e.title} (ID: ${e.id})`;
            candidateElectionSelect.appendChild(opt);
        });
    }

    // Voting Flow
    async function openVotingModal(electionId) {
        if (!state.token) {
            showToast('Please login to view candidates and cast a vote.', 'info');
            showAuthModal(true);
            return;
        }

        const election = state.elections.find(e => e.id == electionId);
        if (!election) return;

        state.selectedElection = election;
        state.selectedCandidateId = null;

        modalElectionTitle.textContent = election.title;
        modalElectionDesc.textContent = election.description;
        modalElectionStatus.textContent = election.status;
        modalElectionStatus.className = `badge-tag ${election.status}`;

        const hasVoted = state.userVotedElections.has(election.id);
        if (hasVoted) {
            votedAlreadyAlert.classList.remove('hidden');
            submitVoteBtn.disabled = true;
        } else {
            votedAlreadyAlert.classList.add('hidden');
            submitVoteBtn.disabled = (election.status !== 'ACTIVE');
        }

        // Fetch Candidates
        candidatesSelectionList.innerHTML = '<div class="text-muted">Loading candidates...</div>';
        showVotingModal(true);

        try {
            const res = await fetch(`/api/elections/${electionId}/candidates`, {
                headers: getAuthHeaders()
            });

            if (!res.ok) throw new Error('Failed to load candidates');

            const candidates = await res.json();
            renderCandidateSelection(candidates, hasVoted);
        } catch (err) {
            candidatesSelectionList.innerHTML = `<div class="text-muted text-danger">${err.message}</div>`;
        }
    }

    function renderCandidateSelection(candidates, hasVoted) {
        candidatesSelectionList.innerHTML = '';

        if (candidates.length === 0) {
            candidatesSelectionList.innerHTML = '<div class="text-muted">No candidates registered for this election yet.</div>';
            return;
        }

        candidates.forEach(c => {
            const card = document.createElement('div');
            card.className = 'candidate-radio-card';
            card.setAttribute('data-id', c.id);

            card.innerHTML = `
                <div class="candidate-icon"><i class="fa-solid fa-user-tie"></i></div>
                <div style="flex: 1;">
                    <strong style="font-size: 1rem; display: block;">${escapeHtml(c.name)}</strong>
                    <span class="role-pill">${escapeHtml(c.party || 'Independent')}</span>
                </div>
                <div class="radio-indicator"><i class="fa-regular fa-circle" style="font-size: 1.2rem; color: var(--text-dim);"></i></div>
            `;

            if (!hasVoted) {
                card.addEventListener('click', () => {
                    document.querySelectorAll('.candidate-radio-card').forEach(el => {
                        el.classList.remove('selected');
                        el.querySelector('.radio-indicator').innerHTML = '<i class="fa-regular fa-circle" style="font-size: 1.2rem; color: var(--text-dim);"></i>';
                    });
                    card.classList.add('selected');
                    card.querySelector('.radio-indicator').innerHTML = '<i class="fa-solid fa-circle-check" style="font-size: 1.2rem; color: var(--primary);"></i>';
                    state.selectedCandidateId = c.id;
                });
            }

            candidatesSelectionList.appendChild(card);
        });
    }

    async function handleVoteSubmit() {
        if (!state.selectedElection || !state.selectedCandidateId) {
            showToast('Please select a candidate to cast your vote.', 'info');
            return;
        }

        if (state.user.role !== 'VOTER') {
            showToast('Only users registered with the VOTER role can cast votes.', 'error');
            return;
        }

        submitVoteBtn.disabled = true;
        submitVoteBtn.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Submitting...';

        try {
            const res = await fetch('/api/votes', {
                method: 'POST',
                headers: getAuthHeaders(),
                body: JSON.stringify({
                    candidateId: state.selectedCandidateId,
                    electionId: state.selectedElection.id
                })
            });

            if (!res.ok) {
                const err = await res.json().catch(() => ({}));
                throw new Error(err.message || 'Failed to submit vote');
            }

            state.userVotedElections.add(state.selectedElection.id);
            localStorage.setItem('nexus_voted_elections', JSON.stringify(Array.from(state.userVotedElections)));

            showToast('🎉 Vote successfully recorded!', 'success');
            showVotingModal(false);
            renderElections();
        } catch (err) {
            showToast(err.message, 'error');
        } finally {
            submitVoteBtn.disabled = false;
            submitVoteBtn.innerHTML = '<i class="fa-solid fa-vote-yea"></i> Confirm & Cast Vote';
        }
    }

    // Election Results Flow
    async function loadElectionResults(electionId) {
        try {
            const res = await fetch(`/api/elections/${electionId}/results`, {
                headers: getAuthHeaders()
            });

            if (!res.ok) throw new Error('Failed to load election results');

            const results = await res.json();
            renderResults(results);
        } catch (err) {
            showToast(err.message, 'error');
        }
    }

    function renderResults(results) {
        resultsPlaceholder.classList.add('hidden');
        resultsContent.classList.remove('hidden');

        resultsElectionTitle.textContent = results.electionTitle;
        const candidates = results.results || [];
        
        // Calculate total votes since it's not provided by backend
        let totalVotes = 0;
        candidates.forEach(c => totalVotes += c.voteCount);

        resultsTotalCount.textContent = totalVotes;
        statTotalVotes.textContent = totalVotes;

        candidatesResultsList.innerHTML = '';

        if (candidates.length === 0) {
            candidatesResultsList.innerHTML = '<div class="text-muted">No candidate results available.</div>';
            winnerBanner.classList.add('hidden');
            return;
        }

        // Sort candidates by vote count descending
        candidates.sort((a, b) => b.voteCount - a.voteCount);
        const leader = candidates[0];

        if (leader && leader.voteCount > 0) {
            winnerBanner.classList.remove('hidden');
            winnerName.textContent = leader.candidateName;
            winnerParty.textContent = leader.party || 'Independent';
            const leaderPercentage = totalVotes > 0 ? (leader.voteCount / totalVotes * 100) : 0;
            winnerVotes.textContent = `${leader.voteCount} Votes (${leaderPercentage.toFixed(1)}%)`;
        } else {
            winnerBanner.classList.add('hidden');
        }

        candidates.forEach((c, idx) => {
            const isWinner = (idx === 0 && c.voteCount > 0);
            const percentage = totalVotes > 0 ? (c.voteCount / totalVotes * 100) : 0;

            const item = document.createElement('div');
            cardItemClass = 'result-item';

            item.className = cardItemClass;
            item.innerHTML = `
                <div class="result-item-header">
                    <div>
                        <strong>${escapeHtml(c.candidateName)}</strong>
                        <span class="role-pill" style="margin-left: 0.4rem;">${escapeHtml(c.party || 'Independent')}</span>
                        ${isWinner ? '<span class="badge-tag" style="margin-left: 0.4rem; padding: 0.1rem 0.4rem; font-size: 0.65rem;"><i class="fa-solid fa-crown"></i> Lead</span>' : ''}
                    </div>
                    <div>
                        <strong>${c.voteCount} votes</strong> <span class="text-muted">(${percentage.toFixed(1)}%)</span>
                    </div>
                </div>
                <div class="progress-track">
                    <div class="progress-fill ${isWinner ? 'winner-fill' : ''}" style="width: ${percentage}%;"></div>
                </div>
            `;

            candidatesResultsList.appendChild(item);
        });
    }

    // Admin Panel Actions
    async function handleCreateElection(e) {
        e.preventDefault();
        if (!state.token || state.user.role !== 'ADMIN') {
            showToast('Admin authorization required', 'error');
            return;
        }

        const title = document.getElementById('electionTitle').value;
        const description = document.getElementById('electionDesc').value;
        const startTime = document.getElementById('electionStart').value;
        const endTime = document.getElementById('electionEnd').value;
        const status = document.getElementById('electionStatus').value;

        try {
            const res = await fetch('/api/elections', {
                method: 'POST',
                headers: getAuthHeaders(),
                body: JSON.stringify({
                    title,
                    description,
                    startTime: new Date(startTime).toISOString().slice(0, 19),
                    endTime: new Date(endTime).toISOString().slice(0, 19),
                    status
                })
            });

            if (!res.ok) {
                const err = await res.json().catch(() => ({}));
                throw new Error(err.message || 'Failed to create election');
            }

            showToast('Election created successfully!', 'success');
            createElectionForm.reset();
            loadElections();
        } catch (err) {
            showToast(err.message, 'error');
        }
    }

    async function handleCreateCandidate(e) {
        e.preventDefault();
        if (!state.token || state.user.role !== 'ADMIN') {
            showToast('Admin authorization required', 'error');
            return;
        }

        const electionId = candidateElectionSelect.value;
        const name = document.getElementById('candidateName').value;
        const party = document.getElementById('candidateParty').value;

        try {
            const res = await fetch('/api/candidates', {
                method: 'POST',
                headers: getAuthHeaders(),
                body: JSON.stringify({
                    name,
                    party,
                    electionId: parseInt(electionId)
                })
            });

            if (!res.ok) {
                const err = await res.json().catch(() => ({}));
                throw new Error(err.message || 'Failed to add candidate');
            }

            showToast('Candidate added successfully!', 'success');
            createCandidateForm.reset();
        } catch (err) {
            showToast(err.message, 'error');
        }
    }

    function renderAdminTable() {
        if (!adminElectionsTableBody) return;
        adminElectionsTableBody.innerHTML = '';

        if (state.elections.length === 0) {
            adminElectionsTableBody.innerHTML = '<tr><td colspan="6" class="text-muted">No elections in database.</td></tr>';
            return;
        }

        state.elections.forEach(e => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>#${e.id}</td>
                <td><strong>${escapeHtml(e.title)}</strong></td>
                <td><span class="status-badge ${e.status}">${e.status}</span></td>
                <td>${new Date(e.startTime).toLocaleString([], { dateStyle: 'short', timeStyle: 'short' })}</td>
                <td>${new Date(e.endTime).toLocaleString([], { dateStyle: 'short', timeStyle: 'short' })}</td>
                <td>
                    <button class="btn btn-icon delete-election-btn" data-id="${e.id}" title="Delete"><i class="fa-solid fa-trash"></i></button>
                </td>
            `;

            adminElectionsTableBody.appendChild(tr);
        });

        document.querySelectorAll('.delete-election-btn').forEach(btn => {
            btn.addEventListener('click', async () => {
                const id = btn.getAttribute('data-id');
                if (confirm(`Are you sure you want to delete Election #${id}?`)) {
                    try {
                        const res = await fetch(`/api/elections/${id}`, {
                            method: 'DELETE',
                            headers: getAuthHeaders()
                        });

                        if (!res.ok) throw new Error('Failed to delete election');

                        showToast('Election deleted', 'info');
                        loadElections();
                    } catch (err) {
                        showToast(err.message, 'error');
                    }
                }
            });
        });
    }

    // Notification Toast System
    function showToast(message, type = 'info') {
        const toastContainer = document.getElementById('toastContainer');
        if (!toastContainer) return;

        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;

        let iconClass = 'fa-info-circle';
        if (type === 'success') iconClass = 'fa-circle-check';
        if (type === 'error') iconClass = 'fa-circle-exclamation';

        toast.innerHTML = `
            <i class="fa-solid ${iconClass}"></i>
            <span>${escapeHtml(message)}</span>
        `;

        toastContainer.appendChild(toast);

        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transform = 'translateX(100%)';
            toast.style.transition = 'all 0.3s ease';
            setTimeout(() => toast.remove(), 300);
        }, 4000);
    }

    function escapeHtml(str) {
        if (!str) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#039;');
    }
});
