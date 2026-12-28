# ---------- Étape 1 : build Angular ----------
FROM node:24-alpine AS build
WORKDIR /app

# Installer les dépendances (cache Docker)
COPY package*.json ./
RUN npm ci

# Copier le code puis construire en mode production
COPY . .
RUN npm run build -- --configuration production

# ---------- Étape 2 : servir avec Nginx ----------
FROM nginx:alpine

COPY nginx.conf /etc/nginx/conf.d/default.conf
# Le projet Angular doit s'appeler "frontend"
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
