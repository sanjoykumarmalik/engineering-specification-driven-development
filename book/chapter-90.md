# Chapter 90 · Enterprise Spring Boot Capstone Project

*Engineering Specification-Driven Development* · Sanjoy Kumar Malik  
Part XVII · Specification-Driven Development with Spring Boot

[← Chapter 89](chapter-89.md) · [Contents](contents.md) · [Chapter lab](../code/chapter-90/README.md) · [Chapter 91 →](chapter-91.md)

## 90.1 Two orders for one customer

Maya buys a pack of labels and two rolls of tape. The checkout spinner turns for a while, disappears, then offers her the same button again. She presses it. By the time the confirmation arrives, an operator can see two new orders. Both have enough stock. Both belong to Maya. Both have a perfectly respectable creation event.

Which order should the operator cancel?

Give yourself a moment before answering. You have a story about Maya and two rows in a database. The story tells you that she meant to buy one cart. The database tells you that two valid requests arrived. If she had ordered another identical cart for the next packing station, those rows would look much the same. The person who has to call her will wish someone had thought about this before the launch meeting.

This is the capstone exercise for Part XVII. We will run the Spring Boot service across a real HTTP connection, ask PostgreSQL what survived each request, and make a release decision. One of the most useful tests passes when two orders appear. Read that sentence again before you ask a coding assistant to repair the test.

### What you are being asked to sign

North wants to try OrderFlow with a small group of buyers. The warehouse manager has offered the training desk for a rehearsal this afternoon. Tomorrow morning the storefront team wants to enable a link to the service for five actual customers. Those invitations create two quite different obligations. At the training desk the team can throw away the database. Tomorrow an accepted order will occupy real stock until somebody releases it or ships it.

You are the engineer presenting the evidence. The product owner decides what customers may be promised. The release operator can refuse traffic, and the warehouse supervisor owns the manual response when a purchase is uncertain. In a solo exercise, write one sentence from each person's perspective. Give the operator the last word on whether the proposed recovery can actually be performed.

By the end, keep a copy of three things. Save the tested application identifier, the test reports associated with it and a signed decision for a named environment. You should be able to explain why a clean build permits one activity today while leaving another on hold tomorrow. If your report says simply that OrderFlow works, give it back to yourself for revision.

## 90.2 Build an inventory of promises

Before opening an IDE, read the order story from Chapter 82. Underline the verbs the customer could observe. A customer submits a cart, receives a result and looks up an order. A warehouse operator expects the available balance to fall for every accepted line and stay intact when a cart is refused. A downstream team wants to learn about a new purchase. You can already anticipate places where two people might disagree about what counts as success.

Start with the downstream team. A row called OrderCreated in a table gives a future relay something to publish. A shipping consumer cannot read a message solely because that row exists. Ask the integration engineer to show you the boundary at which the consumer would acknowledge receipt. There is no such participant in this build. Mark delivery as unobserved. A proposal for a relay belongs with the engineering plan.

Now ask the buyer how an order can be found. The service can return the order's identifier and status to the authenticated owner when supplied with its identifier. Maya has lost the first reply. She cannot supply the identifier printed in that reply. The existing lookup is useful after a successful checkout, yet it provides no recovery route for this particular incident. This is why a capability list should include the information its caller must already possess.

| Promise under review | Evidence available in the lab | Remaining question |
| :--- | :--- | :--- |
| A whole cart is reserved together | Successful and refused carts with stock and line observations | What happens if other stock writers use different rules? |
| A buyer can read a known order | Owner, other buyer and anonymous requests | Does the deployed identity boundary bind the intended person? |
| Each new order leaves an event record | An outbox row joined to the order identifier | Who delivers it and handles repeated delivery? |
| A buyer can safely try again after silence | Two successful creations for the same cart | How will repeated intent be recognized? |

Keep these four rows in view as you read the test class. Each row contains a claim and a limit. When somebody suggests an extra test, ask which word in which claim it would support. This question helps a team spend time on a missing observation instead of producing more variations of a result it already understands.

### Decide which version you are evaluating

Chapters 86 through 88 explored changes around the existing application. Inspect the release tree before assuming any proposal has reached the running service. Look for the mechanism that remembers a command across requests. Find the stock suspension policy in the migration. Locate the job that releases an unpaid reservation. You should be unable to produce those three pieces of runtime evidence from the supplied reference.

There is an easy trap here. A repository search can turn up an excellent policy document, an executable example and a successful transcript for a feature outside the application. Trace the invocation from the controller to the transaction. Then follow the Maven source roots into the packaged application. An isolated decision program in another chapter is useful evidence about that program. It cannot add a branch to an endpoint that never calls it.

Record the exclusions on the [decision sheet](../code/chapter-90/decision.md). If your team later implements one of the proposals, use a fresh sheet. An old passing result means very little after the meaning of a repeated request has changed.

## 90.3 Run a rehearsal someone else can reproduce

Use a regular user account with the Java 21 JDK, Maven and PowerShell setup from Chapter 81. The standard path starts a temporary PostgreSQL process. A machine that restricts temporary executable files may need an approved alternative. The optional container profile requires a working Docker environment. Choose a profile before comparing results between machines.

Read [the rehearsal script](../code/chapter-90/rehearse.ps1). It deliberately copies only the build descriptor and source tree into a new directory. In that copy it adds [ReleaseTest.java](../code/chapter-90/ReleaseTest.java) under the test sources. The chapter project stays outside the working service until you choose to run the exercise. No customer connection settings are required.

From the root of the extracted book, run the following commands.

```powershell
$lab = (Resolve-Path './code/chapter-90').Path
$project = Join-Path $HOME ("orderflow-release-" + [guid]::NewGuid())
pwsh -NoProfile -File "$lab/rehearse.ps1" -Destination $project
if ($LASTEXITCODE -ne 0) { throw 'Keep this directory and inspect the failed build' }
Copy-Item "$lab/decision.md" "$project/decision.md"
Get-ChildItem "$project/target/surefire-reports" -Filter 'TEST-*.xml'
```

For the alternative profile use a separate destination and add `-Containers` to the invocation of the script. Neither profile needs your normal development database. Confirm this by reading the dynamic test settings. They provide the URL, user and password for a database created specifically for the test. The fixture truncates tables. Never point a modified fixture at a shared database.

The final successful message reads `PASS local rehearsal. HOLD external traffic.` The script also prints a digest of the packaged application. Keep the path to the directory with the digest. You may wish to retain the actual file in an approved artifact store. A digest helps identify particular bytes. Two developers rebuilding the same source can obtain different archives when generated metadata varies. Investigate such a difference before making a claim about reproducible packaging.

### Read past the green line

Open the XML for the release tests and find the three case names. The script checks their presence, rejects skips and stops on a failed build. It cannot establish whether you obtained the script and the examples from a trusted revision. A reviewer must still compare the candidate with the agreed baseline and inspect changes to build configuration, test sources and report generation.

The base suite checks the application through MockMvc. The additional class starts the embedded web server on a randomly assigned loopback port. The JDK HTTP client sends JSON across a socket and receives the serialized response. This catches mistakes that can hide behind an in-process controller invocation. For example, the client has to use an actual address and a content type that reaches the expected request converter.

The client still runs on the same machine. It passes through no storefront proxy, gateway or load balancer. It has a bounded wait and it does not implement a retry loop. A proxy with a shorter timeout could hide a reply that this client receives. In your notes, draw a circle around the exact part of the trip that you exercised.

The server also has a deliberate test substitution. Two marker values select synthetic subjects in a test decoder. That lets the HTTP requests exercise bearer handling and the ownership query. An actual issuer never signs those markers. Check the location of that decoder under test sources before you package anything. If someone copies it into the application to make a demonstration easier, stop the rehearsal and restore the original boundary.

## 90.4 Read one purchase from both ends

The first release case submits B before A. The fixture begins with four available units of B and five of A. Maya asks for two of B and one of A. The order of the input has been chosen with care. The service acquires the A lock first even though the buyer listed B first. The order in which the buyer describes the cart need not dictate how concurrent writers acquire resources.

Write the expected result on paper before looking at the test. The service should return 201 with an identifier and PENDING_PAYMENT. A should fall to four. B should fall to two. There must be two line rows associated with that identifier. The event has to identify the same order, and the owner must be Maya. A second buyer should learn no more from requesting this identifier than from requesting an unknown one.

A useful debugging technique is to ask which incorrect implementation could satisfy your first assertion. A controller could generate a UUID and return 201 without committing anything. An implementation could debit the right quantities but exchange the SKUs on the order lines. Another could store an event against a different purchase. The release test follows the identifier across the tables to make these mistakes observable.

Here is the relationship the query relies on. Run it only against an isolated database you control if you recreate the fixture manually. The temporary test database closes at the end of the class. This query is also a readable description of what to look for when reviewing a captured result.

```sql
SELECT p.id, p.owner_id, p.status, l.sku, l.quantity, e.event_id
FROM purchase_order AS p
JOIN order_line AS l ON l.order_id = p.id
JOIN outbox AS e ON e.order_id = p.id
WHERE e.event_type = 'OrderCreated'
ORDER BY p.id, l.sku;
```

Two rows in this result can represent one event. Each line joins to the same event identifier. A reader who counts rows here and announces duplicate delivery has mistaken the shape of a join for a delivery history. Count distinct event identifiers for this particular question and inspect the underlying table when something looks surprising. The separate question of whether a consumer saw an event twice requires observations from that consumer.

### Make a prediction about the next query

Suppose you replace the join to the event table with a left join while leaving the condition in the WHERE clause. Will a purchase with no event appear? The condition still requires an event type. A missing event leaves that value null, so the predicate excludes the row. To search for omissions directly, ask for a purchase for which the relevant event does not exist.

```sql
SELECT p.id
FROM purchase_order AS p
WHERE NOT EXISTS (
    SELECT 1
    FROM outbox AS e
    WHERE e.order_id = p.id
      AND e.event_type = 'OrderCreated'
);
```

For this exercise an empty result is expected after a successful creation. Imagine a future relay that deletes sent rows. The query would then report old, successfully delivered purchases as omissions. The diagnostic is coupled to a retention rule. Include that rule wherever you store the query. A useful production check will need an agreed source of delivery history or an explicit time window with a suitable retention guarantee.

## 90.5 Prove that a refusal leaves yesterday alone

Most rollback examples begin with an empty order table. That is a good first experiment. It gives you a simple expected count and helps you spot a row that should never have been committed. There is also a surprising failure that an empty table cannot reveal. A compensation routine might remove every reservation for a customer, including a perfectly good purchase from yesterday.

The second case starts by making a purchase. Keep the returned identifier. Simulate a separate adjustment that brings the remaining B balance down to one. The next request needs two units of B. There are still four units of A on the shelf. If you were standing at the warehouse desk, what should you see after the failure?

| Observation | After the first purchase | Before the second request | After the refusal |
| :--- | :--- | :--- | :--- |
| Available A | 4 | 4 | 4 |
| Available B | 2 | 1 | 1 |
| Order identifiers | First | First | First |
| Lines belonging to the first order | 2 | 2 | 2 |
| Event records for the first order | 1 | 1 | 1 |

The middle column matters. If the operator compares the final B balance with the balance immediately after the first purchase, the service appears to have lost one unit. The fixture deliberately changed it. Put the observation point immediately before the command whose effect you are assessing. In an active warehouse you may need an inventory journal to separate intervening work. A pair of unqualified screenshots rarely tells you who changed what.

The request sends B first. The service sorts the lock requests by SKU, so A is considered before B. Stock A can change in the persistence context before the shortage becomes known. A runtime refusal leaves the transactional method, and the HTTP advice translates it to a conflict. This exercise checks the balance visible after that response. It makes no assumption about the exact moment Hibernate sent an update to PostgreSQL.

A colleague asks whether the test proves every possible failure will undo the order. Point to the base case that introduces a failing outbox constraint. There the database rejects a later write after the order and line inserts have been attempted. Together these examples exercise different points in the same transaction. Neither tells you what an external carrier would do if you called its service inside the transaction. Avoid promising to undo work you do not control.

### Try a hostile review of the test

Read the assertions as if you had to demonstrate a defect they miss. The refusal check looks at identifiers and counts. A faulty repair that rewrites the quantities on existing lines while preserving their identifiers could escape part of that comparison. A stronger follow-up would capture the original line tuples before the command and compare them afterwards. Include the event identifier in that snapshot if preserving event identity is part of the promise.

Would you add that check now? If the proposed change contains a compensating update or delete, I would. If it changes a documentation template and leaves the transaction untouched, I would first run the existing suite and review the changed template. The value of a new assertion depends on the plausible mistakes introduced by the change. Carry the suggestion forward with the reason it matters.

## 90.6 Let the duplicate test pass

The third release case buys the same cart twice with sufficient stock for both purchases. The expected result is two distinct order identifiers, three units of A left and no B. The outbox must refer to both orders. This is a characterization test. It describes the software you have, including a behavior you might later decide to change.

Why use sufficient stock? If B starts at two, the second request encounters a shortage. A storefront developer may conclude repeated checkout is safe because a second order did not appear. The apparent protection vanishes the day a delivery arrives. A good retry experiment removes accidental barriers to a second success.

The test sends two complete requests and receives two replies. It does not drop a network packet. Use precise language in your demonstration. You have established what happens when the server receives two equivalent requests. You still need to investigate when a client or intermediary might issue the second request. Losing the first reply is one plausible cause. A second browser tab or an operator helping over the phone is another.

![A missing response leads to manual reconciliation. An observed success or refusal still requires checks against the recorded state.](images/chapter-90/decision.png)

*Figure 90.1 · A checkout response determines which observation to make next.* [Mermaid source](images/chapter-90/decision.mmd)

### Turn the incident into a change request

Write a short message to the team that worked through Chapter 86. Give them the identifiers of the two synthetic orders, the common buyer, the cart and the observed balances. Tell them that the storefront cannot distinguish a lost confirmation from a failed purchase. End with a question. What information could travel with the first purchase attempt and survive long enough to identify a retry?

A client-generated command identifier is one possible answer. To review that design, ask where the identifier is created, whether two users can supply the same value safely and how the service recognizes a different cart submitted with a previously seen identifier. Decide who remembers the result, how concurrent first attempts are coordinated and what happens after the record expires. Two teams can agree on the spelling of a header while disagreeing on every one of these behaviors.

Keep the old characterization case available during the change. Two intentional purchases with different command identifiers should still be possible. A second scenario must represent a genuine replay of one command. A third must challenge reuse with a changed cart. Decide what happens when the client omits the identifier. These distinctions prevent a well-meaning fix from collapsing legitimate repeat business.

### Ask Claude Code for a review you can challenge

Use the following request in a clean review session if you have an authorized installation. The manual alternative is to give the same request to another engineer. Supply the release test and the implementation from the same revision.

> Trace the two requests in repeatedPostIsANewPurchase from the HTTP client through the order transaction. List what survives each request and identify the first place where the code could distinguish a retry from a new purchase. If no such decision exists, say which information is missing. Cite the methods you inspected. Do not modify files or assume that proposed features elsewhere in the book are installed.

Watch for a common answer that sounds convincing. The assistant may say the primary key on the order table prevents duplicate creation. Ask when that key is chosen. The service chooses a fresh UUID for each call. A constraint that rejects the same order identifier twice allows two different identifiers for the same human intention. You can resolve the disagreement by putting the test output beside the line that creates the identifier.

## 90.7 Package the artifact you examined

The operator now wants an image for a local demonstration. Resist the temptation to rebuild the service inside an unrelated checkout. The rehearsal already produced an executable archive. Use that archive to prepare a small build context containing just the JAR and the supplied [Dockerfile](../code/chapter-90/Dockerfile). Keeping source trees and machine settings out of the context also makes it easier to explain which files the builder received.

The following optional exercise assumes Docker is available and that your team permits the base image. Continue in the PowerShell session containing `$project` and `$lab`. Review the image reference and follow your organization's image approval process. The teaching Dockerfile uses a mutable Java runtime tag. Record an approved digest in the release version before relying on a repeatable build.

```powershell
$context = Join-Path $HOME ("orderflow-image-" + [guid]::NewGuid())
New-Item -ItemType Directory "$context/target" -Force | Out-Null
Copy-Item "$lab/Dockerfile" $context
$jar = "$project/target/orderflow-1.0.0.jar"
Copy-Item $jar "$context/target/"
$before = (Get-FileHash $jar -Algorithm SHA256).Hash
$after = (Get-FileHash "$context/target/orderflow-1.0.0.jar" -Algorithm SHA256).Hash
if ($before -ne $after) { throw 'Archive changed during staging' }
docker build --tag orderflow:rehearsal $context
if ($LASTEXITCODE -ne 0) { throw 'Image build failed' }
docker image inspect orderflow:rehearsal --format '{{.Id}}'
if ($LASTEXITCODE -ne 0) { throw 'Cannot identify local image' }
```

Compare the printed archive digest from the rehearsal with the one in `$before`. The copy check alone starts too late to detect a replacement between the test run and the staging operation. Record the local image identifier separately. The JAR and the image have different contents, so there is no reason for those two values to agree.

### A separate exercise for an integrated environment

Starting this image requires a disposable PostgreSQL database and an approved issuer reachable from inside the container. A database listening on your workstation's loopback address is usually outside the container's own loopback interface. Resolve the network path with the platform team. Use synthetic identities, short-lived credentials and an isolated environment. The service will apply its migration when it starts. Confirm the database name and authorized use before issuing a start command.

For a local exercise only, provision the four named variables in your shell through your approved development mechanism. Docker receives their names on the command line. The values can still be visible to users with container inspection privileges. Use your platform's secret management facilities for a shared deployment. This command binds the published port to the host loopback address and leaves the service in the foreground.

```powershell
$names = 'ORDERFLOW_URL','ORDERFLOW_USER','ORDERFLOW_PASSWORD','ORDERFLOW_ISSUER'
foreach ($name in $names) {
    if ([string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($name))) {
        throw "Missing $name"
    }
}
docker run --rm --name orderflow-demo -p 127.0.0.1:18080:8080 `
    -e ORDERFLOW_URL -e ORDERFLOW_USER -e ORDERFLOW_PASSWORD -e ORDERFLOW_ISSUER `
    orderflow:rehearsal
if ($LASTEXITCODE -ne 0) { throw 'Inspect the application startup result' }
```

A started process does not settle the identity question. Use the approved integration test client to exercise a valid token for the configured issuer and orderflow audience. Repeat with an otherwise valid token for a different audience, an expired token and no token. Require rejection of each unauthorized request. Ensure the valid subject can read its own known order while another valid subject receives the same missing result as for an unknown identifier. Do not put bearer values in the release record.

The migration creates empty tables. Seed an isolated new training database through an authorized SQL session before trying a successful cart. The following statement assumes those SKUs do not yet exist. A key conflict is a useful warning that you have encountered an unexpected fixture. Investigate it before continuing.

```sql
INSERT INTO stock (sku, available, active)
VALUES ('A', 5, true), ('B', 4, true);
```

Stop the local process with Docker's stop command for orderflow-demo from another shell. Removing the container leaves the external database intact. Have the database owner dispose of the training data under the agreed procedure. If you lack the issuer, database or container environment, label this part unobserved and keep the results from the automated local exercise separate.

## 90.8 Run the release meeting

Give the operator a deliberately awkward starting point. The CI job has produced a candidate. All three local release examples pass. The storefront team has arranged a demonstration for tomorrow and wants to send invitations this afternoon. Ask the group to make separate decisions for the training desk and the five buyers. Allow ten minutes, then exchange notes before reading the worked decision below.

### What would stop the trial?

Start with a single checkout whose result cannot be determined. Someone must be able to stop further submissions through the trial route, explain the uncertainty to the customer and investigate whether inventory was consumed. If the route cannot be isolated from the normal storefront, the proposed pilot boundary is already in doubt. Ask the operator to demonstrate the isolation step against a synthetic route or mark it untested.

Closing the route prevents new submissions through that path. It cannot undo an accepted purchase. Before removing a candidate instance, consider requests that have already entered the service. Preserve their correlation information, wait for the agreed drain interval and obtain an account of unfinished work. Replacing an application binary while ignoring orders it wrote can leave the earlier version facing records it cannot interpret.

Choose a person to resolve each ambiguous purchase and a second person to review the decision. Restrict access to the approved operational view. A customer name and a similar amount may suggest a match, yet neither identifies a particular attempt. When the evidence is insufficient, keep the case open and tell the customer when they will next hear from you. Guessing which order to cancel simply moves the uncertainty onto the customer.

### Read the performance claim carefully

The planning exercise included a proposed latency target. Suppose someone shows the time for the twenty competing requests in the test suite and asks whether the target has been met. Ask where each observation starts, how requests arrived, how many requests were served during a steady interval and which failures were included. Twenty test threads starting together measure a particular contention experiment. They give no reliable description of sustained customer traffic.

Design a separate workload with a known mix of ordinary and contested SKUs. Record the distribution of cart sizes, the proportion of requests that fail validation and how often one order overlaps another. Separate successful checkout latency from refusal latency. A run dominated by quick rejections can look wonderfully fast while almost nobody can buy anything. Keep attempted and completed rates alongside the latency distribution.

If the proposed run sends 200 requests each second for ten minutes, the intended total is 120,000 attempts. Check that the driver actually issued them. A driver waiting for each slow response before scheduling the next request may offer much less work during the very period you need to understand. Record timeouts explicitly. After the run reconcile accepted quantities with inventory movement. Performance evidence loses much of its value when the fast service has quietly stopped reserving stock.

### A worked decision

**Training desk.** Permit a supervised rehearsal using disposable stock after the reports and candidate identity have been reviewed. The operator may demonstrate successful purchase, refusal, owner lookup and repeated submission. Do not connect a fulfillment consumer. End the exercise by showing that the disposable records can be accounted for and retired. Preserve only the approved evidence.

**Five customer invitations.** Hold them. The team has observed duplicate creation, lacks a demonstrated way to recover a lost confirmation and has yet to establish live identity behavior or operating capacity. There is also no working payment or release lifecycle in the reference service. Even a single successful purchase could reserve inventory indefinitely. Reducing the number of buyers does nothing to define who releases that inventory.

**Next review.** Ask the product owner to choose the repeated intent contract. Ask engineering to demonstrate a safe terminal outcome for an unpaid purchase and a recovery path for an ambiguous one. Ask operations to exercise the stop procedure and reconcile an interrupted attempt. Return with evidence for the actual integration and workload. Record a new date only after each owner understands what would change the decision.

## 90.9 What to keep when the framework changes

Take one artifact from this part of the book into a technical interview or a team review. The most useful choice may be the small BMAD customization from Chapter 84. Show the question a reviewer initially failed to ask. Show the instruction that introduced it, the rendered result, the case that exposed a bypass and the rollback. Then show the service test that independently establishes whether a refused basket consumed stock.

Now imagine the organization replaces the development framework. Which items need rewriting? The extension's installation path and the way it is rendered may change. The warehouse example, the stock balances and the expectation that the first purchase survives the second refusal travel well. Preserve those first. They make it possible to judge the new workflow without learning its vocabulary in advance.

One final exercise is worth doing with somebody who has never seen the repository. Give that person Maya's two confirmations and your decision sheet. Let them ask you questions for five minutes. If their first question is which order to cancel, listen carefully to the evidence they request. If the evidence is unavailable, write down where you wish the system had captured it. You have just found the beginning of another specification.

The first parcel in this book was waiting in a warehouse while someone tried to establish whether it could still be cancelled. Maya's two orders leave us with a related problem. A person needs to act, a record appears to offer an answer, and one missing fact changes what is safe to do. The most valuable line you write tomorrow may be the example that makes that missing fact impossible to overlook. In Part XVIII we will take that habit back to the beginning and plan a service before the first application file exists.

[← Chapter 89](chapter-89.md) · [Contents](contents.md) · [Chapter 91 →](chapter-91.md)
