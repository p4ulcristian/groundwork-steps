# A step may return a promise in ClojureScript

> The user's decision, 2026-11-28 (Groundwork on Node: groundwork-node answers named messages on a Node server, Claudia first). Since v0.2.0.

**Decision:** in ClojureScript, a step's `:enter` may return its context or a promise of it. `run-steps-until-answered` runs the steps in order; after a step that returns a promise, the rest wait for it, and the result is a promise of the last context (rejected when a step's promise fails). Steps that return their context run straight on, as before. Two helpers: `promise?` and `then` (f now, or once the promise has its value).

On the JVM nothing changes: a step blocks and returns its context, `promise?` is always false, and `run-steps-until-answered` is the same reduce.

**Why:** on Node a step that reads a file or a database can only hand back a promise. Without this, steps could not answer anything on a Node server.

**Instead of:**
- **a separate async runner:** two runners to keep the same; a handler would have to say which it needs
- **core.async:** a dependency for what a promise already does on Node and in the browser
