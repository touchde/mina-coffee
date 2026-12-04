import { test } from "node:test";
import assert from "node:assert/strict";
import { unitPrice } from "../src/prices.js";

test("a member's latte: 6000, 20% off, then 10% tax", () => {
  assert.equal(unitPrice(6000, true), 5280);
});

test("a latte for someone who is not a member: 6000 plus 10% tax", () => {
  assert.equal(unitPrice(6000, false), 6600);
});
