/**
 * PDF PREVIEW & DOWNLOAD
 */

document.addEventListener('DOMContentLoaded', function () {
    // Print button
    const printBtn = document.getElementById('print-btn');
    if (printBtn) {
        printBtn.addEventListener('click', function () {
            window.print();
        });
    }

    // Download PDF button
    const downloadBtn = document.getElementById('download-pdf-btn');
    if (downloadBtn) {
        downloadBtn.addEventListener('click', function () {
            const pdfUrl = this.dataset.pdfUrl;
            if (pdfUrl) {
                downloadPDF(pdfUrl);
            }
        });
    }
});

/**
 * Download PDF file
 */
function downloadPDF(url) {
    showLoading();

    fetch(url)
        .then(response => response.blob())
        .then(blob => {
            const link = document.createElement('a');
            link.href = window.URL.createObjectURL(blob);
            link.download = url.split('/').pop();
            link.click();
            hideLoading();
            showToast('PDF téléchargé avec succès', 'success');
        })
        .catch(error => {
            console.error('Error downloading PDF:', error);
            hideLoading();
            showToast('Erreur lors du téléchargement du PDF', 'danger');
        });
}
/**

Preview PDF in modal
*/
function previewPDF(pdfUrl) {
    const modal = document.getElementById('pdf-preview-modal');
    const iframe = document.getElementById('pdf-iframe');
    if (modal && iframe) {
        iframe.src = pdfUrl;
        modal.classList.add('active');
    }
}

/**
 * Send PDF by email (future feature)
 */
function sendPDFByEmail(recuId) {
    showLoading();

    fetch(`/recus/${recuId}/send-email`, {  // ✅ Correction ici
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        }
    })
        .then(response => response.json())
        .then(data => {
            hideLoading();
            if (data.success) {
                showToast('Email envoyé avec succès', 'success');
            } else {
                showToast("Erreur lors de l'envoi de l'email", 'danger');
            }
        })
        .catch(error => {
            console.error('Error sending email:', error);
            hideLoading();
            showToast("Erreur lors de l'envoi de l'email", 'danger');
        });
}
