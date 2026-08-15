Stage 1 — Basic Event Flow ✅

Already completed:

Music Platform
│
│ publish
▼
Kafka
│
│ consume
▼
Analytics Service

Proven concepts:

Producer
Topic
Partition
Consumer
Consumer Group
JSON serialization
Asynchronous processing
Stage 2 — Consumer Groups

Start with:

                 Kafka
                   │
             song-played
              /         \
       partition 0    partition 1
            │              │
            └──────┬───────┘
                   │
             analytics-service
                   │
             Consumer 1

Then run two Analytics instances:

                 Kafka
                   │
          ┌────────┴────────┐
          │                 │
     partition 0       partition 1
          │                 │
     Consumer 1        Consumer 2
          │                 │
          └────────┬────────┘
                   │
             same group

Observe:

One partition can only be actively consumed by one consumer within the same consumer group.

Then create another consumer group:

                 Kafka
                   │
          ┌────────┴────────┐
          │                 │
analytics-service   recommendation-service
group               group
│                 │
▼                 ▼
gets event        gets event

The same event can independently reach different consumer groups.

This distinction is fundamental.

Stage 3 — Consumer Failure

Intentionally break a consumer.

Suppose:

Consumer 1
│
├── partition 0
└── partition 1

Consumer 1 crashes.

The consumer group detects the failure and performs a rebalance.

If Consumer 2 is alive:

Before


Consumer 1 → P0
Consumer 2 → P1




Consumer 1 💥




After rebalance


Consumer 2 → P0
Consumer 2 → P1

Learn:

Consumer heartbeat
Polling
Session timeout
Rebalancing
Partition reassignment

This is much more valuable than creating another topic.

Stage 4 — Consumer Lag

Deliberately make Analytics slow.

Imagine:

Producer
│
│ 1000 events/sec
▼
Kafka
│
▼
Analytics
│
│ 100 events/sec

Kafka does not need to stop the producer.

The consumer falls behind and consumer lag increases.

Example:

Kafka


├── Event 1001
├── Event 1002
├── Event 1003
├── Event 1004
├── ...
└── Event 100000

Questions to answer:

How do I know Analytics is falling behind?

How do I increase processing capacity?

Potentially:

1 Consumer
↓
2 Consumers
↓
4 Consumers

provided there are enough partitions.

This naturally leads to horizontal scaling.

Stage 5 — Event Replay

Imagine Analytics has a bug:

10 million events processed
↓
Analytics calculation was wrong

Kafka retains events.

Conceptually:

Kafka


0 ─────────────────────────────── 10M
↑
Consumer

We can move the consumer's offset backward:

0 ─────────────────────────────── 10M
↑
replay from here

and rebuild analytics.

This demonstrates one of Kafka's powerful properties:

Historical events can be replayed by consuming from an earlier offset.

We will actually perform this experiment rather than only discussing it.

Stage 6 — Duplicate Processing

Consider:

Kafka
│
│ event
▼
Consumer
│
▼
PostgreSQL
│
│ COMMIT
▼
Database updated

Then:

💥 Consumer crashes

before the Kafka offset is committed.

When the consumer restarts:

Kafka
│
│ same event again
▼
Consumer

Analytics could become:

Before:


song A = 100


Event processed:


song A = 101


Crash


Event processed again:


song A = 102  ❌

Core concept:

At-least-once delivery + non-idempotent processing = duplicate side effects.

This is one of the most important concepts of V3.

Stage 7 — Build Idempotency

Solve duplicate processing.

Instead of blindly doing:

count++

introduce an event identity:

eventId
songId
playedAt

and maintain processing state:

eventId → processed

First delivery:

Event ABC
↓
not processed
↓
process
↓
mark ABC processed

Duplicate delivery:

Event ABC
↓
already processed
↓
ignore

Result:

100
↓
101

not:

100
↓
101
↓
102
Stage 8 — Real Production Failure Scenarios
Consumer crashes
Consumer 💥

Questions:

What happens?
Who detects the failure?
What happens to the partition?
Where does the next consumer start?
Kafka temporarily unavailable
Producer
↓
Kafka ❌

Questions:

Does the user request fail?
Should publishing be synchronous?
Should the producer retry?
What are the trade-offs?
Analytics database unavailable
Kafka
↓
Consumer
↓
PostgreSQL ❌

Questions:

What happens to the event?
Should the consumer acknowledge it?
Should processing retry?
How do we prevent data loss?
Consumer processing is slow
Producer: 1000/sec
Consumer: 100/sec

Questions:

What happens to lag?
How do we detect it?
How do we scale consumers?
What role do partitions play?
Duplicate event
Event ABC
Event ABC

Question:

How do we protect the database from duplicate side effects?

Poison message

Suppose:

Event 1 ✅
Event 2 ✅
Event 3 💀
Event 4
Event 5

Event 3 always fails.

We don't want:

Event 3
↓
retry
↓
retry
↓
retry
↓
retry

to continuously block useful processing.

This leads to concepts such as:

Error handling
Retry strategies
Dead-letter topics
Engineering Methodology

Every experiment follows:

Problem
↓
Understand why it happens
↓
Reproduce it
↓
Measure / observe it
↓
Design solution
↓
Implement solution
↓
Break it again
↓
Understand the trade-off

This is closer to production engineering than simply:

Add Kafka
↓
Add Redis
↓
Add Kubernetes
↓
Add 15 microservices
↓
Done

The goal is deep understanding, not technology accumulation.

V3 Laboratory

Keep the system intentionally small.

Primary topic:

song-played

Primary event:

SongPlayedEvent

Use this single event to understand:

Producer
↓
Kafka
↓
Partition
↓
Consumer Group
↓
Consumer
↓
Processing
↓
Failure
↓
Replay
↓
Idempotency

The objective is not to prove:

"I can create Kafka topics."

The objective is to reach the point where, when asked:

"What happens if your Kafka consumer crashes after processing the event but before committing the offset?"

I can mentally walk through:

Partition
↓
Offset
↓
Poll
↓
Business processing
↓
DB transaction
↓
Crash
↓
Offset not committed
↓
Rebalance / restart
↓
Same event delivered
↓
Duplicate side effect
↓
Idempotency

That is the level of understanding V3 is intended to achieve.

V3 Completion Criteria

V3 will be considered complete when I can confidently explain and demonstrate:

Producer → Kafka → Consumer flow
Topics and partitions
Consumer groups
Multiple consumers in the same group
Multiple consumer groups receiving the same event
Consumer failure and rebalancing
Consumer lag
Scaling consumers using partitions
Kafka offsets
Event replay
At-least-once delivery
Duplicate processing
Idempotency
Consumer/database failure handling
Retry behavior
Poison messages
Dead-letter topics
Trade-offs involved in each solution

Once these concepts are understood deeply with SongPlayedEvent, applying the same architecture to other business events becomes primarily an application of the same underlying event-driven concepts.

Final V3 Goal

Understand how an event-driven distributed system behaves not only when everything works, but also when consumers crash, databases fail, events are duplicated, consumers fall behind, and historical events need to be replayed.

The goal is not to build more features.

The goal is to understand how production systems behave under failure and scale.