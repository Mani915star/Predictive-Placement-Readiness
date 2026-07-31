/**
 * Placement Readiness Application JS Module
 */
document.addEventListener('DOMContentLoaded', function () {
  console.log('Placement Readiness Engine Client JS Loaded.');

  // Initialize Tooltips & Popovers if Bootstrap available
  if (typeof bootstrap !== 'undefined') {
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function (tooltipTriggerEl) {
      return new bootstrap.Tooltip(tooltipTriggerEl);
    });
  }

  // Live Score Calculator Preview on Form Inputs
  const form = document.getElementById('assessmentForm');
  if (form) {
    const inputs = form.querySelectorAll('input, select');
    inputs.forEach(input => {
      input.addEventListener('input', updateFormLivePreview);
      input.addEventListener('change', updateFormLivePreview);
    });
    updateFormLivePreview();
  }
});

function updateFormLivePreview() {
  const cgpaEl = document.getElementById('cgpa');
  const codingEl = document.getElementById('codingScore');
  const aptitudeEl = document.getElementById('aptitudeScore');
  const commEl = document.getElementById('communicationScore');
  const mockEl = document.getElementById('mockInterviewScore');
  const projectsEl = document.getElementById('projects');
  const certsEl = document.getElementById('certifications');
  const internshipEl = document.getElementById('internship');
  const hackathonEl = document.getElementById('hackathon');

  if (!cgpaEl || !codingEl || !aptitudeEl || !commEl || !mockEl) return;

  const cgpa = parseFloat(cgpaEl.value) || 0;
  const coding = parseInt(codingEl.value) || 0;
  const aptitude = parseInt(aptitudeEl.value) || 0;
  const comm = parseInt(commEl.value) || 0;
  const mock = parseInt(mockEl.value) || 0;
  const projects = parseInt(projectsEl ? projectsEl.value : 0) || 0;
  const certs = parseInt(certsEl ? certsEl.value : 0) || 0;
  const internship = (internshipEl && (internshipEl.value === 'true' || internshipEl.checked)) ? 4.0 : 0.0;
  const hackathon = (hackathonEl && (hackathonEl.value === 'true' || hackathonEl.checked)) ? 4.0 : 0.0;

  // Formula matching Java engine
  const cgpaPts = (Math.min(10.0, Math.max(0, cgpa)) / 10.0) * 20.0;
  const codingPts = (Math.min(100, Math.max(0, coding)) / 100.0) * 20.0;
  const aptitudePts = (Math.min(100, Math.max(0, aptitude)) / 100.0) * 15.0;
  const commPts = (Math.min(100, Math.max(0, comm)) / 100.0) * 15.0;
  const mockPts = (Math.min(100, Math.max(0, mock)) / 100.0) * 10.0;
  const projectPts = Math.min(4, projects) * 2.0;
  const certPts = Math.min(3, certs) * 1.333333333;

  const total = Math.round((cgpaPts + codingPts + aptitudePts + commPts + mockPts + projectPts + certPts + internship + hackathon) * 10) / 10;

  const previewValEl = document.getElementById('liveScoreVal');
  const previewBadgeEl = document.getElementById('liveScoreBadge');

  if (previewValEl) {
    previewValEl.textContent = total.toFixed(1) + '%';
  }

  if (previewBadgeEl) {
    if (total >= 85) {
      previewBadgeEl.className = 'badge bg-success fs-6';
      previewBadgeEl.textContent = 'Excellent';
    } else if (total >= 70) {
      previewBadgeEl.className = 'badge bg-info fs-6';
      previewBadgeEl.textContent = 'Good';
    } else if (total >= 55) {
      previewBadgeEl.className = 'badge bg-warning text-dark fs-6';
      previewBadgeEl.textContent = 'Average';
    } else {
      previewBadgeEl.className = 'badge bg-danger fs-6';
      previewBadgeEl.textContent = 'Needs Improvement';
    }
  }
}

/**
 * Render Skill Radar Chart using Chart.js
 */
function renderSkillRadarChart(canvasId, labels, dataScores) {
  const ctx = document.getElementById(canvasId);
  if (!ctx || typeof Chart === 'undefined') return;

  new Chart(ctx, {
    type: 'radar',
    data: {
      labels: labels,
      datasets: [{
        label: 'Achieved Skill Score (%)',
        data: dataScores,
        backgroundColor: 'rgba(79, 70, 229, 0.25)',
        borderColor: '#4f46e5',
        pointBackgroundColor: '#8b5cf6',
        pointBorderColor: '#fff',
        pointHoverBackgroundColor: '#fff',
        pointHoverBorderColor: '#4f46e5',
        borderWidth: 2
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      scales: {
        r: {
          angleLines: { color: 'rgba(0, 0, 0, 0.1)' },
          grid: { color: 'rgba(0, 0, 0, 0.08)' },
          suggestedMin: 0,
          suggestedMax: 100,
          ticks: { backdropColor: 'transparent', stepSize: 20 }
        }
      },
      plugins: {
        legend: { display: false }
      }
    }
  });
}

/**
 * Render History Line Chart using Chart.js
 */
function renderHistoryLineChart(canvasId, dateLabels, scoreData) {
  const ctx = document.getElementById(canvasId);
  if (!ctx || typeof Chart === 'undefined') return;

  new Chart(ctx, {
    type: 'line',
    data: {
      labels: dateLabels,
      datasets: [{
        label: 'Placement Readiness (%)',
        data: scoreData,
        fill: true,
        backgroundColor: 'rgba(6, 182, 212, 0.15)',
        borderColor: '#06b6d4',
        tension: 0.35,
        pointRadius: 5,
        pointBackgroundColor: '#06b6d4',
        pointBorderColor: '#ffffff',
        pointBorderWidth: 2
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      scales: {
        y: {
          min: 0,
          max: 100,
          ticks: { stepSize: 20 }
        }
      },
      plugins: {
        legend: { display: false }
      }
    }
  });
}

/**
 * Render Admin Placement Readiness Distribution Chart
 */
function renderAdminDistributionChart(canvasId, counts) {
  const ctx = document.getElementById(canvasId);
  if (!ctx || typeof Chart === 'undefined') return;

  new Chart(ctx, {
    type: 'doughnut',
    data: {
      labels: ['Excellent', 'Good', 'Average', 'Needs Improvement'],
      datasets: [{
        data: counts,
        backgroundColor: ['#10b981', '#0284c7', '#f59e0b', '#ef4444'],
        borderWidth: 2,
        borderColor: '#ffffff'
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: { position: 'bottom' }
      }
    }
  });
}
