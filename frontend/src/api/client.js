import axios from 'axios'

const baseURL = 'http://localhost:8080'

/**
 * All calls to your Spring API (JWT / cookies belong here only).
 */
export const apiClient = axios.create({
  baseURL,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Attach JWT for secured routes, e.g.:
// apiClient.interceptors.request.use((config) => {
//   const token = localStorage.getItem('token')
//   if (token) config.headers.Authorization = `Bearer ${token}`
//   return config
// })

apiClient.interceptors.response.use(
  (res) => res,
  (err) => Promise.reject(err),
)

/**
 * Use ONLY for presigned S3 PUT. No baseURL, no auth headers — extra headers break SigV4.
 */
export const s3PutAxios = axios.create()
