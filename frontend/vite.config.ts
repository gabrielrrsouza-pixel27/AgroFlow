import {defineConfig} from 'vite'
import tailwind from '@tailwindcss/vite'
export default defineConfig({
	plugins: [tailwind()],
	server: {proxy: {'/api': 'http://localhost:8080'}},
	build: {
		rollupOptions: {
			output: {
				manualChunks(id) {
					if (id.includes('/node_modules/recharts/') || id.includes('/node_modules/victory-vendor/')) return 'charts'
					if (id.includes('/node_modules/')) return 'vendor'
				}
			}
		}
	}
})
