# Angular frontend

The Angular application provides administrator, teacher, parent, and student dashboards. It calls the same-origin `/api/v1` endpoints through Spring Cloud Gateway. The Angular interceptor adds the bearer token to school API requests.

With Node.js 24, run `npm ci` and `npm start`. The development proxy forwards API requests to the gateway on port 8081. Use the commands in the [project README](../README.md) to run the entire stack or create a production build.
