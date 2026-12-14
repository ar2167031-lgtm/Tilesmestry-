package com.example.util

import android.content.Context
import android.content.Intent
import android.util.Base64
import androidx.core.content.FileProvider
import com.example.data.local.GalleryPhotoEntity
import com.example.data.local.PublicMasonInfo
import java.io.File

/**
 * Generates a standalone mobile-friendly HTML Public Customer Profile Website
 * containing ONLY public contact details and public work photos.
 * NEVER includes work rates, bills, or private customer data.
 */
object PublicSiteHtmlExporter {

    fun exportAndSharePublicHtml(
        context: Context,
        mason: PublicMasonInfo,
        publicPhotos: List<GalleryPhotoEntity>
    ) {
        val dir = File(context.cacheDir, "profiles").apply { mkdirs() }
        val file = File(dir, "${mason.slug}_profile.html")

        val avatarTag = encodeLocalImageToDataUri(mason.photoPath)?.let {
            """<img src="$it" alt="${esc(mason.name)}" style="width:96px;height:96px;border-radius:50%;object-fit:cover;border:3px solid #0F766E;" />"""
        } ?: """<div style="width:96px;height:96px;border-radius:50%;background:#0F766E;color:#fff;display:inline-flex;align-items:center;justify-content:center;font-size:36px;font-weight:800;">${esc(mason.name.take(1))}</div>"""

        val galleryHtml = publicPhotos.joinToString("\n") { p ->
            val src = encodeLocalImageToDataUri(p.photoPath) ?: return@joinToString ""
            """
            <div style="border-radius:12px;overflow:hidden;border:1px solid #E2E8F0;background:#fff;">
              <img src="$src" style="width:100%;height:170px;object-fit:cover;display:block;" />
              <div style="padding:8px;font-size:13px;font-weight:600;">${esc(p.caption.ifBlank { p.category })}</div>
            </div>
            """.trimIndent()
        }

        val waNum = mason.whatsapp.ifBlank { mason.phone }.filter { it.isDigit() }.takeLast(10)
        val html = """
<!DOCTYPE html>
<html lang="hi">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width,initial-scale=1.0" />
<title>${esc(mason.name)} - Tile & Granite Mistri</title>
</head>
<body style="margin:0;font-family:system-ui,sans-serif;background:#F1F5F9;color:#0F172A;">
  <div style="background:#0F766E;color:#fff;padding:14px 16px;font-weight:800;font-size:18px;">Tile & Granite Mistri Profile</div>
  <div style="max-width:680px;margin:0 auto;padding:14px;">
    <div style="background:#fff;border-radius:14px;padding:18px;text-align:center;margin-bottom:14px;box-shadow:0 1px 4px rgba(0,0,0,.08);">
      $avatarTag
      <h1 style="margin:10px 0 4px;font-size:22px;">${esc(mason.name)} ${if (mason.isVerified) "<span style='background:#DBEAFE;color:#1E40AF;font-size:12px;padding:3px 8px;border-radius:99px;'>✓ Verified</span>" else ""}</h1>
      <div style="color:#475569;font-size:14px;">${if (mason.city.isNotBlank()) "📍 ${esc(mason.city)}" else ""} ${if (mason.experienceYears > 0) "• 🛠️ ${mason.experienceYears} Years Experience" else ""}</div>
      ${if (mason.bio.isNotBlank()) "<p style='margin:10px 0 0;color:#334155;'>${esc(mason.bio)}</p>" else ""}
      <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-top:16px;">
        <a href="tel:${esc(mason.phone)}" style="background:#0F766E;color:#fff;padding:12px;border-radius:10px;text-decoration:none;font-weight:700;">📞 Call Now</a>
        <a href="https://wa.me/91$waNum" style="background:#16A34A;color:#fff;padding:12px;border-radius:10px;text-decoration:none;font-weight:700;">💬 WhatsApp</a>
      </div>
    </div>
    <div style="background:#fff;border-radius:14px;padding:16px;box-shadow:0 1px 4px rgba(0,0,0,.08);">
      <h2 style="margin:0 0 12px;font-size:18px;color:#0F766E;">📸 हमारे काम के फोटो (Work Gallery)</h2>
      <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
        ${galleryHtml.ifBlank { "<p style='color:#64748B;'>No public photos uploaded yet.</p>" }}
      </div>
    </div>
  </div>
</body>
</html>
        """.trimIndent()

        file.writeText(html, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/html"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "${mason.name} - Tile Mistri Profile")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "पब्लिक वेबसाइट भेजें / Share Public Website"))
    }

    private fun encodeLocalImageToDataUri(path: String): String? {
        if (path.isBlank()) return null
        val f = File(path)
        if (!f.exists() || f.length() > 1_500_000L) return null
        return runCatching {
            val b64 = Base64.encodeToString(f.readBytes(), Base64.NO_WRAP)
            "data:image/jpeg;base64,$b64"
        }.getOrNull()
    }

    private fun esc(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
}
