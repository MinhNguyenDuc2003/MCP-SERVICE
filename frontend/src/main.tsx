import React from 'react'
import ReactDOM from 'react-dom/client'

import App from './App'
import I18nextContext from '@/contexts/I18nextContext'
import './index.css'

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <I18nextContext>
      <App />
    </I18nextContext>
  </React.StrictMode>,
)
