# SPDX-FileCopyrightText: 2026 UltimateNotes contributors
# SPDX-License-Identifier: GPL-3.0-or-later

# Project-specific R8 rules. Libraries in use ship their own consumer rules.

# Reproducible builds: R8 does not always narrow the continuation parameter of this coroutines
# helper the same way from one build to the next. Keeping it unoptimised gives the same bytes
# every time.
-keepclassmembers,allowshrinking,allowobfuscation class kotlinx.coroutines.flow.FlowKt__LimitKt {
    *** *emitAbort$FlowKt__LimitKt(...);
}
