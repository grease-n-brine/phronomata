# phronomata

> **Project Status: NEGATIVE.** The flat recurrent reservoir, co-activity eligibility traces, and scalar-valence weight updates have not yet improved performance beyond a matched frozen-weight control in the initial 1D cursor experiment. Phronomata is therefore being retained as a falsification-oriented study.

**Local credit assignment in recurrent sensorimotor control**

Phronomata examines whether a flat recurrent network can learn sensorimotor control through local activity histories and shared scalar feedback. The present objective is to determine whether this learning mechanism fails, and to characterize the conditions under which failure occurs, before introducing additional structure or claiming a viable learning principle.

## Implemented experiment

The current Java program demonstrates a one-dimensional cursor task. A cursor and target are represented by normalized positions in `[-1, 1]`. Two input nodes receive cursor and target position, one output node determines cursor movement, and the remaining nodes form a recurrent pool.

Each episode starts from a reset reservoir state. At every tick:

1. Cursor and target positions are injected into the input slice.
2. Prior activations are copied before the synchronous reservoir update.
3. The trace updater decays old traces and accumulates local co-activity.
4. The action decoder converts output activation into bounded cursor movement.
5. Success or failure supplies a scalar terminal valence.

The same reservoir can be run with terminal valence disabled or enabled. The entry point compares a frozen-weight run with a valence-learning run under matched random seeds.

## Recurrent dynamics

The network consists of $N$ leaky units with potential $h_i$, activation $a_i$, gain $g_i$, bias $b_i$, and retention $r_i \in [0,1)$. A directed weight $W_{ij}$ connects source $i$ to destination $j$. For tick $t$, the synchronous update is

$d_j(t) = \sum_{i=0}^{N-1} a_i(t-1)W_{ij}(t) + I_j(t) + b_j$

$h_j(t) = r_j h_j(t-1) + (1-r_j)d_j(t)$

$a_j(t) = \tanh\left(g_j h_j(t)\right)$

Units have no assigned spatial coordinates or layer membership. Connectivity and index-addressed input and output slices supply the complete interface.

## Local plasticity

The eligibility trace uses local co-activity between each source and destination:

$e_{ij}(t) = \lambda e_{ij}(t-1) + a_i(t-1)a_j(t)$

$W_{ij}(t+1) = W_{ij}(t) + \eta v(t)e_{ij}(t)$

Here $\lambda$ controls trace persistence, $\eta$ is the learning rate, and $v(t)$ is scalar valence. This is a reward-modulated local plasticity rule, not an exact policy-gradient or backpropagation-through-time procedure.

## Status

The implementation provides recurrent dynamics, transient input injection, episode reset, index-addressed action decoding, eligibility-trace accumulation and decay, and scalar-valence weight updates. Focused unit tests cover the core reservoir, layout, decoder, trace, valence, and cursor-task behavior.

## Initial results

In a deterministic demonstration using seed 42, 200 episodes, a 40-tick limit, and the same cursor and target draws for both conditions, the local-trace and scalar-valence configuration produced no measurable improvement over frozen weights:

| Condition | Success | Mean steps | Mean final distance |
| --- | ---: | ---: | ---: |
| Frozen weights | 3.0% | 38.83 | 0.650 |
| Local trace and scalar valence | 3.0% | 38.83 | 0.650 |

Both conditions exhausted the episode limit on nearly every run and ended far from the target on average. This result is limited to the current network, task interface, parameters, and seed. It is not evidence that eligibility traces or scalar valence can never learn this setting, but it does not currently support that hypothesis.
