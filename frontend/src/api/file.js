import { apiClient } from './client'

/**
 * Normalizes heterogeneous backend shapes into a stable view model.
 * @param {Record<string, unknown>} raw
 */
export function normalizeFile(raw) {
  const id = String(
    raw.id ??
      raw.fileId ??
      raw.storedFileName ??
      `${raw.originalFileName ?? raw.fileName ?? 'file'}-${raw.size ?? ''}`,
  )
  const displayName =
    raw.originalFileName ??
    raw.fileName ??
    raw.name ??
    raw.storedFileName ??
    'Untitled'
  const version = raw.version != null ? String(raw.version) : '—'
  const size =
    typeof raw.size === 'number'
      ? raw.size
      : Number(raw.fileSize ?? raw.bytes ?? 0) || 0
  const contentType =
    raw.contentType ?? raw.mimeType ?? 'application/octet-stream'
  const updatedAt =
    raw.updatedAt ?? raw.modifiedAt ?? raw.lastModified ?? raw.createdAt
  const owner =
    raw.ownerName ?? raw.owner ?? raw.uploadedBy ?? raw.sharedBy ?? null
  const storedFileName = raw.storedFileName ?? raw.storedName ?? null
  const key = raw.key ?? raw.s3Key ?? raw.objectKey ?? null

  return {
    id,
    displayName,
    version,
    size,
    contentType,
    updatedAt,
    owner,
    storedFileName,
    key,
    raw,
  }
}

/** Spring `ApiResponse<T>` and similar wrappers */
export function unwrapApiPayload(data) {
  if (data == null) return data
  if (typeof data !== 'object') return data
  if ('data' in data && data.data != null) return data.data
  if ('body' in data && data.body != null) return data.body
  if ('result' in data && data.result != null) return data.result
  return data
}

function ensureApiSuccess(payload) {
  if (
    payload &&
    typeof payload === 'object' &&
    'success' in payload &&
    payload.success === false
  ) {
    throw new Error(payload.message || 'Request failed')
  }
  return payload
}

/** Map common presign field variants to what the upload service expects. */
export function normalizePresignResponse(raw) {
  const o = unwrapApiPayload(raw)
  if (!o || typeof o !== 'object') {
    throw new Error('Upload URL response was empty or invalid.')
  }
  const uploadUrl =
    o.uploadUrl ??
    o.uploadURL ??
    o.url ??
    o.presignedUrl ??
    o.presignedURL ??
    o.signedUrl ??
    o.signedURL
  const key = o.key ?? o.s3Key ?? o.objectKey ?? o.s3ObjectKey
  const fileId = o.fileId ?? o.id ?? o.file_id
  const storedFileName = o.storedFileName ?? o.stored_name ?? o.storedFile ?? o.filename
  const version = o.version

  return {
    ...o,
    uploadUrl,
    key,
    fileId,
    storedFileName,
    version,
  }
}

/**
 * Backend supports `application/json` (Spring @RequestBody) and
 * `application/x-www-form-urlencoded` (@RequestParam). JSON first, then form.
 */
async function postFileEndpoint(path, fields) {
  const entries = Object.fromEntries(
    Object.entries(fields).filter(([, v]) => v != null && v !== ''),
  )

  try {
    const { data } = await apiClient.post(path, entries, {
      headers: { 'Content-Type': 'application/json' },
    })
    ensureApiSuccess(data)
    return data
  } catch (e1) {
    const s1 = e1?.response?.status
    if (s1 !== 415 && s1 !== 400 && s1 !== 406) throw e1
  }

  const form = new URLSearchParams()
  for (const [k, v] of Object.entries(entries)) {
    form.set(k, String(v))
  }
  const { data } = await apiClient.post(path, form, {
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  })
  ensureApiSuccess(data)
  return data
}

export async function requestUploadUrl({ fileName, contentType }) {
  const data = await postFileEndpoint('/file/upload-url', { fileName, contentType })
  return normalizePresignResponse(data)
}

export async function confirmUpload(payload) {
  const body = {
    ...payload,
    fileId: Number(payload.fileId),
    size: Number(payload.size),
  }
  const data = await postFileEndpoint('/file/confirm-upload', body)
  return unwrapApiPayload(data)
}

export async function fetchMyFiles() {
  const { data } = await apiClient.get('/file/my')
  ensureApiSuccess(data)
  const list = Array.isArray(data) ? data : data?.files ?? data?.content ?? unwrapApiPayload(data) ?? []
  const arr = Array.isArray(list) ? list : []
  return arr.map(normalizeFile)
}

export async function fetchSharedFiles() {
  const { data } = await apiClient.get('/file/shared')
  ensureApiSuccess(data)
  const list = Array.isArray(data) ? data : data?.files ?? data?.content ?? unwrapApiPayload(data) ?? []
  const arr = Array.isArray(list) ? list : []
  return arr.map(normalizeFile)
}

/**
 * @param {number|string} fileId
 * @param {number|string|{ targetUserId?: number|string, userId?: number|string }} targetOrBody
 */
export async function shareFile(fileId, targetOrBody) {
  const targetUserId =
    typeof targetOrBody === 'number' || typeof targetOrBody === 'string'
      ? targetOrBody
      : targetOrBody?.targetUserId ?? targetOrBody?.userId
  const form = new URLSearchParams({ targetUserId: String(targetUserId) })
  const { data } = await apiClient.post(`/file/${fileId}/share`, form, {
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  })
  ensureApiSuccess(data)
  return data
}

export async function deleteFile(fileId) {
  await apiClient.delete(`/file/${fileId}/delete`)
}

export function downloadFileUrl(fileId) {
  const base = apiClient.defaults.baseURL || ''
  return `${base.replace(/\/$/, '')}/file/${fileId}/download`
}
