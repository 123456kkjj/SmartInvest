FROM --platform=$TARGETPLATFORM dockerhub.grgbanking.com:5000/nginx:1.23-${TARGETARCH}
RUN rm -rf /usr/share/nginx/html/
ADD dist /usr/share/nginx/html