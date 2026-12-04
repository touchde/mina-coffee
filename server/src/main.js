// Start the server: http://localhost:4000/graphql (PORT changes the port).
import { createServer } from "node:http";
import { makeApp } from "./app.js";

const port = Number(process.env.PORT ?? 4000);
createServer(makeApp()).listen(port, () => {
  console.log(`Mina Coffee API on http://localhost:${port}/graphql`);
});
