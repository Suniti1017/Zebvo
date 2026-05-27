/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        ink: '#142027',
        mist: '#eef4f7',
        line: '#d5e2e7',
        teal: '#0f766e',
        coral: '#d45d45',
        plum: '#6d5bd0',
        amber: '#d7932b'
      }
    }
  },
  plugins: []
};
