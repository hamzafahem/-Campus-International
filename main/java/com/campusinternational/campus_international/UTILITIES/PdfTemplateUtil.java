package com.campusinternational.campus_international.UTILITIES;

public class PdfTemplateUtil {

    /**
     * Obtenir le CSS pour le PDF selon le pays
     */
    public static String getPdfStyles() {
        return """
                <style>
                    @page {
                        size: A4;
                        margin: 2cm;
                    }
                    body {
                        font-family: 'Arial', sans-serif;
                        font-size: 12pt;
                        color: #333;
                    }
                    .header {
                        text-align: center;
                        margin-bottom: 30px;
                    }
                    .logo {
                        max-width: 150px;
                    }
                    h1 {
                        color: #FF6B35;
                        font-size: 24pt;
                        text-align: center;
                        text-decoration: underline;
                    }
                    .info-section {
                        margin: 20px 0;
                    }
                    .info-label {
                        font-weight: bold;
                    }
                    table {
                        width: 100%;
                        border-collapse: collapse;
                        margin: 20px 0;
                    }
                    table, th, td {
                        border: 1px solid #333;
                    }
                    th, td {
                        padding: 10px;
                        text-align: left;
                    }
                    th {
                        background-color: #f0f0f0;
                        font-weight: bold;
                    }
                    .footer {
                        margin-top: 40px;
                        font-size: 10pt;
                        color: #666;
                    }
                    .signature-section {
                        margin-top: 50px;
                        display: flex;
                        justify-content: space-between;
                    }
                    .signature-box {
                        width: 45%;
                        text-align: center;
                    }
                </style>
                """;
    }

    /**
     * Obtenir le logo en base64 (à implémenter)
     */
    public static String getLogoBase64() {
        // TODO: Implémenter la conversion du logo en base64
        return "";
    }
}
