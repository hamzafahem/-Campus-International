/**
 * DASHBOARD STATISTICS & CHARTS
 */

document.addEventListener('DOMContentLoaded', function () {
    // Animate stat numbers
    animateStatNumbers();

    // Load charts if Chart.js is available
    if (typeof Chart !== 'undefined') {
        loadChartsData();
    }
});

/**
 * Animate stat numbers on page load
 */
function animateStatNumbers() {
    const statNumbers = document.querySelectorAll('[data-animate-number]');

    statNumbers.forEach(element => {
        const target = parseFloat(element.textContent);
        const duration = 1500;
        const increment = target / (duration / 16);
        let current = 0;

        const timer = setInterval(() => {
            current += increment;
            if (current >= target) {
                current = target;
                clearInterval(timer);
            }
            element.textContent = Math.floor(current).toLocaleString('fr-FR');
        }, 16);
    });
}

/**
 * Load charts data
 */
function loadChartsData() {
    // Monthly revenue chart
    const revenueChartCanvas = document.getElementById('revenue-chart');
    if (revenueChartCanvas) {
        fetch('/api/dashboard/revenue-data')
            .then(response => response.json())
            .then(data => {
                createRevenueChart(revenueChartCanvas, data);
            })
            .catch(error => console.error('Error loading revenue data:', error));
    }

    // Clients by country chart
    const countryChartCanvas = document.getElementById('country-chart');
    if (countryChartCanvas) {
        fetch('/api/dashboard/clients-by-country')
            .then(response => response.json())
            .then(data => {
                createCountryChart(countryChartCanvas, data);
            })
            .catch(error => console.error('Error loading country data:', error));
    }
}

/**
 * Create revenue chart
 */
function createRevenueChart(canvas, data) {
    new Chart(canvas, {
        type: 'line',
        data: {
            labels: data.labels,
            datasets: [{
                label: 'Revenus (DH)',
                data: data.values,
                borderColor: '#FF6B35',
                backgroundColor: 'rgba(255, 107, 53, 0.1)',
                tension: 0.4,
                fill: true
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: false
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: function (value) {
                            return value.toLocaleString('fr-FR') + ' DH';
                        }
                    }
                }
            }
        }
    });
}

/**
 * Create country distribution chart
 */
function createCountryChart(canvas, data) {
    new Chart(canvas, {
        type: 'doughnut',
        data: {
            labels: data.labels,
            datasets: [{
                data: data.values,
                backgroundColor: [
                    '#3B82F6',
                    '#EF4444',
                    '#10B981',
                    '#F59E0B',
                    '#8B5CF6',
                    '#EC4899'
                ]
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'bottom'
                }
            }
        }
    });
}