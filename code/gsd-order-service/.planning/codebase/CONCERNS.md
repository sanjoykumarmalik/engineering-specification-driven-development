# Review findings

Unauthenticated input and quoted prices require a trusted edge in a real deployment. Replay records are deleted lazily, so storage retention needs a cleanup policy. The relay holds a row lock during a network wait. Investigate starvation, bounded retries, broker authentication and alerting before operating it. Reads can issue extra line queries per page. Measure with realistic histories.
