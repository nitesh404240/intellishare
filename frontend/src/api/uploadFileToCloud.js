import { s3PutAxios } from './client'
import { confirmUpload, requestUploadUrl } from './file'

const EXT_TO_MIME = {
  pdf: 'application/pdf',
  zip: 'application/zip',
  png: 'image/png',
  jpg: 'image/jpeg',
  jpeg: 'image/jpeg',
  gif: 'image/gif',
  webp: 'image/webp',
  txt: 'text/plain',
  json: 'application/json',
  csv: 'text/csv',
  doc: 'application/msword',
  docx: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
  xls: 'application/vnd.ms-excel',
  xlsx: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
}

/**
 * Presigned URLs are signed for an exact Content-Type. Strip charset so it matches S3.
 * @param {string} ct
 */
export function normalizeContentType(ct) {
  if (!ct || !String(ct).trim()) return 'application/octet-stream'
  return String(ct).split(';')[0].trim()
}

/**
 * @param {File} file
 */
export function resolveContentTypeForUpload(file) {
  if (file.type && file.type.trim()) return normalizeContentType(file.type.trim())
  const ext = file.name.split('.').pop()?.toLowerCase()
  if (ext && EXT_TO_MIME[ext]) return EXT_TO_MIME[ext]
  return 'application/octet-stream'
}

/**
 * @param {File} file
 * @param {(pct: number) => void} [onProgress]
 */
export async function uploadFileToCloud(file, onProgress) {
  const contentType = resolveContentTypeForUpload(file)

  const meta = await requestUploadUrl({
    fileName: file.name,
    contentType,
  })

  const { uploadUrl, key, fileId, storedFileName } = meta

  if (!uploadUrl || fileId == null || fileId === '') {
    throw new Error(
      'Upload URL response was incomplete (missing uploadUrl or fileId). Check API field names.',
    )
  }
  if (!key) {
    throw new Error('Upload URL response was incomplete (missing key). Check API field names.')
  }

  const effectiveStoredName =
    (storedFileName && String(storedFileName)) ||
    String(key).split('/').filter(Boolean).pop() ||
    ''

  if (!effectiveStoredName) {
    throw new Error('Upload URL response was incomplete (could not determine storedFileName).')
  }

  await s3PutAxios.put(uploadUrl, file, {
    headers: { 'Content-Type': contentType },
    maxBodyLength: Infinity,
    maxContentLength: Infinity,
    onUploadProgress: (evt) => {
      if (!evt.total || !onProgress) return
      onProgress(Math.round((evt.loaded / evt.total) * 100))
    },
  })

  await confirmUpload({
    fileId,
    key,
    storedFileName: effectiveStoredName,
    contentType,
    size: file.size,
  })

  return meta
}
