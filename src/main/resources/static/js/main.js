document.addEventListener('DOMContentLoaded', () => {
    initTheme();
    initMobileNav();
    initSearch();
    initSorting();
    initDeleteConfirmation();
    initLoader();
    initValidation();
});

/* ==========================================
   1. Theme Management (Light/Dark)
   ========================================== */
function initTheme() {
    const themeToggleBtn = document.getElementById('themeToggle');
    const themes = ['light', 'dark'];
    
    // Get stored theme or default to light
    let currentTheme = localStorage.getItem('theme') || 'light';
    // Migrate from cyberpunk if stored
    if (currentTheme === 'cyberpunk') currentTheme = 'light';
    setTheme(currentTheme);

    if (themeToggleBtn) {
        themeToggleBtn.addEventListener('click', () => {
            currentTheme = currentTheme === 'light' ? 'dark' : 'light';
            setTheme(currentTheme);
            localStorage.setItem('theme', currentTheme);
        });
    }
}

function setTheme(theme) {
    document.documentElement.setAttribute('data-theme', theme);
    // Update all theme toggle buttons on the page
    const buttons = document.querySelectorAll('#themeToggle');
    buttons.forEach(btn => {
        if (theme === 'light') {
            btn.textContent = '☀️';
            btn.title = 'Switch to Dark Mode';
        } else {
            btn.textContent = '🌙';
            btn.title = 'Switch to Light Mode';
        }
    });
}

/* ==========================================
   2. Mobile Navigation Toggle
   ========================================== */
function initMobileNav() {
    const hamburger = document.querySelector('.nav-hamburger');
    const navLinks = document.querySelector('.nav-links');

    if (hamburger && navLinks) {
        hamburger.addEventListener('click', () => {
            navLinks.classList.toggle('active');
            hamburger.textContent = navLinks.classList.contains('active') ? '✕' : '☰';
        });

        // Close nav when clicking a link on mobile
        navLinks.querySelectorAll('a, button[type="submit"]').forEach(el => {
            el.addEventListener('click', () => {
                if (window.innerWidth <= 768) {
                    navLinks.classList.remove('active');
                    hamburger.textContent = '☰';
                }
            });
        });
    }
}

/* ==========================================
   3. Client-side Real-time Search & Filter
   ========================================== */
function initSearch() {
    const searchInputs = document.querySelectorAll('.search-input');
    
    searchInputs.forEach(input => {
        input.addEventListener('input', function() {
            const filterValue = this.value.toLowerCase().trim();
            const table = document.querySelector('.table');
            if (!table) return;
            
            const rows = table.querySelectorAll('tbody tr:not(.no-records-row)');
            let visibleRowsCount = 0;
            
            rows.forEach(row => {
                let rowText = '';
                const cells = row.querySelectorAll('td');
                cells.forEach(cell => {
                    rowText += ' ' + cell.textContent.toLowerCase();
                });
                
                if (rowText.includes(filterValue)) {
                    row.style.display = '';
                    visibleRowsCount++;
                    
                    cells.forEach(cell => {
                        if (cell.querySelector('a') || cell.querySelector('button') || cell.querySelector('form') || cell.querySelector('img')) return;
                        
                        const text = cell.textContent;
                        if (filterValue && text.toLowerCase().includes(filterValue)) {
                            const escapeReg = filterValue.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
                            const regex = new RegExp(`(${escapeReg})`, 'gi');
                            cell.innerHTML = text.replace(regex, '<mark style="background-color: var(--warning-light); color: var(--text-primary); padding: 0.1rem 0.2rem; border-radius: 2px;">$1</mark>');
                        } else {
                            cell.innerHTML = text; // Reset
                        }
                    });
                } else {
                    row.style.display = 'none';
                }
            });
            
            let noRecordsRow = table.querySelector('.no-records-row');
            if (visibleRowsCount === 0) {
                if (!noRecordsRow) {
                    noRecordsRow = document.createElement('tr');
                    noRecordsRow.classList.add('no-records-row');
                    const colSpan = table.querySelectorAll('thead th').length || 10;
                    noRecordsRow.innerHTML = `
                        <td colspan="${colSpan}" style="text-align: center; color: var(--text-muted); padding: 3rem;">
                            🔍 No matching records found for "${this.value}"
                        </td>
                    `;
                    table.querySelector('tbody').appendChild(noRecordsRow);
                } else {
                    noRecordsRow.querySelector('td').innerHTML = `🔍 No matching records found for "${this.value}"`;
                    noRecordsRow.style.display = '';
                }
            } else if (noRecordsRow) {
                noRecordsRow.style.display = 'none';
            }
        });
    });
}

/* ==========================================
   4. Dynamic Column Sorting
   ========================================== */
function initSorting() {
    const table = document.querySelector('.table');
    if (!table) return;
    
    const headers = table.querySelectorAll('th');
    headers.forEach((header, index) => {
        if (header.textContent.trim() && !header.classList.contains('no-sort') && header.textContent.toLowerCase() !== 'action' && header.textContent.toLowerCase() !== 'actions') {
            header.classList.add('sortable');
            
            header.addEventListener('click', () => {
                const isAsc = header.classList.contains('asc');
                
                headers.forEach(h => {
                    h.classList.remove('asc');
                    h.classList.remove('desc');
                });
                
                const direction = isAsc ? 'desc' : 'asc';
                header.classList.add(direction);
                
                sortTable(table, index, direction);
            });
        }
    });
}

function sortTable(table, columnIndex, direction) {
    const tbody = table.querySelector('tbody');
    const rows = Array.from(tbody.querySelectorAll('tr:not(.no-records-row):not(.no-sort-row)'));
    
    rows.sort((rowA, rowB) => {
        let cellA = rowA.querySelectorAll('td')[columnIndex].textContent.trim();
        let cellB = rowB.querySelectorAll('td')[columnIndex].textContent.trim();
        
        let valA = cellA.replace(/[%$]/g, '');
        let valB = cellB.replace(/[%$]/g, '');
        
        if (valA.includes('/') && !isNaN(valA.split('/')[0])) {
            valA = valA.split('/')[0];
        }
        if (valB.includes('/') && !isNaN(valB.split('/')[0])) {
            valB = valB.split('/')[0];
        }
        
        const numA = parseFloat(valA);
        const numB = parseFloat(valB);
        
        if (!isNaN(numA) && !isNaN(numB)) {
            return direction === 'asc' ? numA - numB : numB - numA;
        }
        
        return direction === 'asc' 
            ? cellA.localeCompare(cellB, undefined, { numeric: true, sensitivity: 'base' })
            : cellB.localeCompare(cellA, undefined, { numeric: true, sensitivity: 'base' });
    });
    
    rows.forEach(row => tbody.appendChild(row));
}

/* ==========================================
   5. Custom Non-blocking Deletion Modal
   ========================================= */
function initDeleteConfirmation() {
    const deleteLinks = document.querySelectorAll('a[href*="/delete"], .btn-delete-confirm');
    
    let modalOverlay = document.getElementById('customDeleteModal');
    if (!modalOverlay) {
        modalOverlay = document.createElement('div');
        modalOverlay.id = 'customDeleteModal';
        modalOverlay.className = 'modal-overlay';
        modalOverlay.innerHTML = `
            <div class="modal-box">
                <div class="modal-icon">⚠️</div>
                <div class="modal-title">Are you sure?</div>
                <div class="modal-desc">This action is permanent and cannot be undone. Are you sure you want to delete this record?</div>
                <div class="modal-buttons">
                    <button id="modalCancelBtn" class="btn btn-secondary btn-sm">Cancel</button>
                    <button id="modalConfirmBtn" class="btn btn-danger btn-sm">Confirm Delete</button>
                </div>
            </div>
        `;
        document.body.appendChild(modalOverlay);
    }
    
    const cancelBtn = modalOverlay.querySelector('#modalCancelBtn');
    const confirmBtn = modalOverlay.querySelector('#modalConfirmBtn');
    let targetUrl = '';
    
    deleteLinks.forEach(link => {
        link.addEventListener('click', function(e) {
            e.preventDefault();
            targetUrl = this.getAttribute('href');
            modalOverlay.classList.add('active');
        });
    });
    
    cancelBtn.addEventListener('click', () => {
        modalOverlay.classList.remove('active');
        targetUrl = '';
    });
    
    confirmBtn.addEventListener('click', () => {
        if (targetUrl) {
            modalOverlay.classList.remove('active');
            window.location.href = targetUrl;
        }
    });
    
    modalOverlay.addEventListener('click', (e) => {
        if (e.target === modalOverlay) {
            modalOverlay.classList.remove('active');
            targetUrl = '';
        }
    });
}

/* ==========================================
   6. Dynamic Spinner Loader
   ========================================== */
function initLoader() {
    let loader = document.getElementById('globalLoader');
    if (!loader) {
        loader = document.createElement('div');
        loader.id = 'globalLoader';
        loader.className = 'loader-overlay';
        loader.innerHTML = `
            <div class="spinner"></div>
            <div style="color: #ffffff; font-weight: 700; font-size: 1.1rem;" id="loaderText">Processing...</div>
        `;
        document.body.appendChild(loader);
    }

    const forms = document.querySelectorAll('form');
    forms.forEach(form => {
        form.addEventListener('submit', () => {
            showLoader("Processing request...");
        });
    });

    const confirmBtn = document.getElementById('modalConfirmBtn');
    if (confirmBtn) {
        confirmBtn.addEventListener('click', () => {
            showLoader("Deleting record...");
        });
    }

    const downloadLinks = document.querySelectorAll('a[href*="/download"]');
    downloadLinks.forEach(link => {
        link.addEventListener('click', () => {
            showLoader("Generating Performance Report PDF...");
            setTimeout(hideLoader, 3000);
        });
    });
}

function showLoader(text = "Processing...") {
    const loader = document.getElementById('globalLoader');
    const loaderText = document.getElementById('loaderText');
    if (loader && loaderText) {
        loaderText.textContent = text;
        loader.classList.add('active');
    }
}

function hideLoader() {
    const loader = document.getElementById('globalLoader');
    if (loader) {
        loader.classList.remove('active');
    }
}

/* ==========================================
   7. Custom Frontend Validation Rules
   ========================================== */
function initValidation() {
    const forms = document.querySelectorAll('form');
    forms.forEach(form => {
        form.addEventListener('submit', function(e) {
            let isValid = true;
            let errorMessage = '';

            // 1. Email check
            const emailInputs = form.querySelectorAll('input[type="email"]');
            emailInputs.forEach(input => {
                const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
                if (input.value && !emailRegex.test(input.value)) {
                    isValid = false;
                    errorMessage = 'Please enter a valid email address structure.';
                    highlightError(input);
                }
            });

            // 2. Password length check
            const passwordInputs = form.querySelectorAll('input[type="password"]');
            passwordInputs.forEach(input => {
                if (input.value && input.value.length < 6) {
                    isValid = false;
                    errorMessage = 'Password must be at least 6 characters long.';
                    highlightError(input);
                }
            });

            // 3. Marks range check
            const marksInput = form.querySelector('input[name="marks"], input[name="marksObtained"]');
            const maxMarksInput = form.querySelector('input[name="maxMarks"]');
            if (marksInput) {
                const val = parseFloat(marksInput.value);
                if (isNaN(val) || val < 0 || val > 100) {
                    isValid = false;
                    errorMessage = 'Marks value must be a valid float/integer between 0 and 100.';
                    highlightError(marksInput);
                }
                if (maxMarksInput && val > parseFloat(maxMarksInput.value)) {
                    isValid = false;
                    errorMessage = 'Marks obtained cannot exceed maximum marks.';
                    highlightError(marksInput);
                }
            }

            // 4. Attendance classes range check
            const attendedInput = form.querySelector('input[name="attendedClasses"]');
            const totalInput = form.querySelector('input[name="totalClasses"]');
            const attendancePctInput = form.querySelector('input[name="attendance"]');
            if (attendedInput && totalInput) {
                const attended = parseInt(attendedInput.value);
                const total = parseInt(totalInput.value);
                if (attended < 0 || total < 1 || attended > total) {
                    isValid = false;
                    errorMessage = 'Attended lectures cannot exceed total classes, and total classes must be positive.';
                    highlightError(attendedInput);
                }
            }
            if (attendancePctInput) {
                const val = parseFloat(attendancePctInput.value);
                if (isNaN(val) || val < 0 || val > 100) {
                    isValid = false;
                    errorMessage = 'Attendance percentage must be between 0 and 100.';
                    highlightError(attendancePctInput);
                }
            }

            if (!isValid) {
                e.preventDefault();
                e.stopPropagation();
                alert('⚠️ ' + errorMessage);
                hideLoader(); // Hide loader overlay on validation failure
            }
        });
    });
}

function highlightError(input) {
    input.style.borderColor = 'var(--danger)';
    input.focus();
    setTimeout(() => {
        input.style.borderColor = '';
    }, 4000);
}
