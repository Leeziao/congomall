import axios from 'axios'
import { getStore } from '/utils/storage'
axios.defaults.timeout = 10000
axios.defaults.headers.post['Content-Type'] = 'application/x-www=form-urlencoded'

const authHeaders = () => {
  const token = getStore('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
}

export default {
  fetchGet (url, params = {}) {
    return new Promise((resolve, reject) => {
      axios.get(url, {
        ...params,
        headers: {
          ...(params.headers || {}),
          ...authHeaders()
        }
      }).then(res => {
        resolve(res.data)
      }).catch(error => {
        reject(error)
      })
    })
  },
  fetchPost (url, params = {}) {
    return new Promise((resolve, reject) => {
      axios.post(url, params, { headers: authHeaders() }).then(res => {
        resolve(res.data)
      }).catch(error => {
        reject(error)
      })
    })
  }
}
