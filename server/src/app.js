// The server's request handler, separate from main.js so tests can call it directly.
import { createYoga } from "graphql-yoga";
import { makeSchema } from "./schema.js";

export function makeApp() {
  return createYoga({
    schema: makeSchema(),
    graphqlEndpoint: "/graphql",
    landingPage: false,
    logging: false,
  });
}
