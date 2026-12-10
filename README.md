# phronomata

**Local credit assignment in recurrent sensorimotor control**

Phronomata is an exploratory framework for investigating learning in a flat recurrent network with local activity traces and a shared scalar feedback signal. Cursor displacement, key presses, and clicks provide a sensorimotor setting in which to examine temporal credit assignment. The framework is organized around a question: under what conditions, if any, can this restricted learning mechanism acquire closed-loop control under delayed feedback? Trace duration, exploration, connectivity, and training initial states are variables through which that question can be examined.

## Recurrent dynamics

The network consists of $N$ leaky units with potential $h_i$, activation $a_i$, gain $g_i$, bias $b_i$, and retention $r_i \in [0,1)$. A directed weight $W_{ij}$ connects source $i$ to destination $j$. For tick $t$, the update is

$$
\begin{aligned}
d_j(t) &= \sum_{i=0}^{N-1} a_i(t-1)W_{ij}(t) + I_j(t) + b_j, \\
h_j(t) &= r_j h_j(t-1) + (1-r_j)d_j(t), \\
a_j(t) &= \tanh\!\left(g_j h_j(t)\right).
\end{aligned}
$$

All recurrent inputs use the same prior activation vector. Updates are therefore synchronous. External drive $I_j(t)$ accumulates within a tick and is cleared after the state update. Weights and eligibility traces use source-destination indexing.

Units have no assigned spatial coordinates or layer membership. The intended control interface assigns sensory drive and action readout to disjoint index sets within the pool. Recurrent connectivity supplies the temporal coupling; the interface supplies the correspondence between network activity and task variables.

## Local plasticity and temporal credit

The proposed learning mechanism associates each connection with a decaying eligibility trace and applies a common scalar valence $v(t)$ to eligible connections. A candidate co-activity rule is

$$
\begin{aligned}
e_{ij}(t) &= \lambda e_{ij}(t-1) + a_i(t-1)a_j(t), \\
W_{ij}(t+1) &= W_{ij}(t) + \eta v(t)e_{ij}(t),
\end{aligned}
$$

where $\lambda \in [0,1)$ controls trace persistence and $\eta$ is the learning rate. This rule illustrates the class of local updates of interest. Raw feedback, baseline-centered feedback, and prediction residuals provide different possible definitions of valence, each with a different effect on the expected update.

A co-activity trace records association between local activity and subsequent feedback. It does not by itself identify the causal contribution of a connection to task return. In recurrent dynamics, several connections may remain eligible after an action, including connections unrelated to its outcome. Longer trace persistence extends the interval over which feedback can influence weights and also increases overlap between candidate causes.

No trajectory is differentiated through time. A policy-gradient interpretation would additionally require a specified stochastic policy and an eligibility estimator derived from that policy; co-activity alone supplies neither. The candidate update is a reward-modulated local plasticity rule whose ability to assign useful temporal credit remains an open question.

Structural pruning introduces a further intervention on the dynamics. Magnitude-based and trace-based criteria expose different aspects of connectivity: a connection with low recent eligibility may still be important in states rarely visited during training. Thresholds, pruning intervals, and the possibility of connection regrowth offer additional ways to examine the relation between network structure and behavior.

## State visitation and reverse curricula

Delayed feedback and insufficient state visitation impose distinct constraints. A local rule cannot associate activity with successful outcomes if exploration never produces those outcomes. Reverse curricula offer a way to vary this constraint by concentrating initial states near task completion and progressively extending the remaining control horizon. The initial-state distribution and the conditions for extending that horizon are themselves objects of investigation.

Exploration may act on inputs, actions, or plasticity updates. These interventions alter both the states encountered and the activity eligible for reinforcement. Their interaction with trace persistence may help explain why a local rule produces useful behavior in one setting and fails in another. Behavior acquired near a goal also raises a transfer question: whether the same dynamics remain effective when control begins farther from completion.

## Questions the framework supports

The framework provides a setting for examining questions such as:

- How does trace persistence affect the association between past activity and delayed feedback?
- When does valence modulation produce persistent behavioral change, and when does it primarily amplify recurrent activity?
- How do exploration and training initial states affect access to informative feedback?
- Under what conditions does pruning preserve, disrupt, or reorganize an acquired behavior?
- How sensitive is behavior to recurrent state, initialization, and the timing of external input?

Frozen weights, altered feedback timing, shorter traces, and alternative starting states are possible interventions for separating these effects. Task completion, action sequences, weight evolution, retained connectivity, and activation saturation provide complementary observations. Their relevance depends on the particular question and environment.

State snapshots are intended to support trajectory inspection, rollback, and comparisons from a common starting condition. For recurrent control, that condition includes internal activity and environment state as well as weights; exact replay also depends on traces, pending inputs, and random-generator state. These facilities serve exploratory work without prescribing a benchmark suite or a fixed evaluation protocol.