import request from './request'

export function sendMessage(data) {
  return request.post('/internal/chatbot/message', data)
}

export function getFaqs() {
  return request.get('/internal/chatbot/faqs')
}