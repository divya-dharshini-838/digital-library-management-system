import 'vuetify/styles'
import '@mdi/font/css/materialdesignicons.css'
import { createVuetify } from 'vuetify'

export default createVuetify({
  theme: {
    defaultTheme: 'libraryTheme',
    themes: {
      libraryTheme: {
        dark: false,
        colors: {
          primary: '#0F2342',
          secondary: '#1D3557',
          accent: '#C59B27',
          background: '#FBF8F3',
          surface: '#FFFFFF',
          'surface-variant': '#F4EFE6',
          success: '#1E7E5A',
          warning: '#C87D1E',
          error: '#B83232',
          info: '#2B5B84',
          'on-primary': '#FFFFFF',
          'on-background': '#1A2233',
          'on-surface': '#1A2233',
        }
      }
    }
  },
  defaults: {
    VBtn: {
      rounded: 'lg',
      elevation: 0,
      style: 'text-transform: none; font-weight: 600; letter-spacing: 0.01em;'
    },
    VCard: {
      rounded: 'lg',
      elevation: 0
    },
    VTextField: {
      variant: 'outlined',
      density: 'comfortable',
      color: 'primary'
    },
    VSelect: {
      variant: 'outlined',
      density: 'comfortable',
      color: 'primary'
    },
    VAutocomplete: {
      variant: 'outlined',
      density: 'comfortable',
      color: 'primary'
    },
    VTextarea: {
      variant: 'outlined',
      density: 'comfortable',
      color: 'primary'
    },
    VChip: {
      rounded: 'md'
    }
  }
})
