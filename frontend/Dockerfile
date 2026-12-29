FROM nginx:alpine
ENV NGINX_ENTRYPOINT_LOCAL_RESOLVERS=1
ENV GATEWAY_URL=http://gateway-service:9999
COPY nginx.conf /etc/nginx/templates/default.conf.template
COPY dist/frontend/browser /usr/share/nginx/html
EXPOSE 80
