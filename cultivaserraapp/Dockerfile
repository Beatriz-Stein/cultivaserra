FROM node:20
WORKDIR /app
COPY package.json .
COPY tsconfig.json .
COPY tsconfig.app.json .
COPY vite.config.ts .
COPY tailwind.config.js .
COPY postcss.config.js .
COPY index.html .
COPY src ./src
COPY public ./public
RUN npm install
EXPOSE 5173
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0", "--port", "5173"]
