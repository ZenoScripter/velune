from __future__ import annotations

import json
import os
import subprocess
import tempfile
import unittest
from pathlib import Path

from scripts.ai_quality_gate import find_bash

ROOT = Path(__file__).resolve().parents[2]
CLAUDE_ROOT = ROOT / ".agents" / "claude"
HOOK = CLAUDE_ROOT / "hooks" / "user-prompt-submit.sh"


def route(prompt: str, *, with_pstack: bool = False) -> str:
    bash = find_bash()
    if not bash:
        raise unittest.SkipTest("Bash is required for Claude prompt routing test")
    with tempfile.TemporaryDirectory() as directory:
        config = Path(directory)
        env = os.environ.copy()
        env["CLAUDE_CONFIG_DIR"] = str(config)
        env["CLAUDE_PROJECT_DIR"] = str(ROOT)
        if with_pstack:
            plugin = config / "pstack"
            for name in ("unslop", "technical-writing", "tdd", "blast-radius"):
                skill = plugin / "skills" / name / "SKILL.md"
                skill.parent.mkdir(parents=True, exist_ok=True)
                skill.write_text(f"# {name}\n", encoding="utf-8")
            registry = config / "plugins" / "installed_plugins.json"
            registry.parent.mkdir(parents=True, exist_ok=True)
            registry.write_text(
                json.dumps(
                    {
                        "plugins": {
                            "pstack@cursor-plugins": [
                                {"scope": "project", "projectPath": str(ROOT), "installPath": str(plugin)}
                            ]
                        }
                    }
                ),
                encoding="utf-8",
            )
        result = subprocess.run(
            [bash, str(HOOK)],
            input=json.dumps({"prompt": prompt}),
            text=True,
            capture_output=True,
            check=True,
            cwd=ROOT,
            env=env,
        )
    payload = json.loads(result.stdout)
    return payload["hookSpecificOutput"]["additionalContext"]



class ClaudePromptRoutingTest(unittest.TestCase):
    def test_claude_context_budget_stays_compact(self) -> None:
        settings = json.loads((CLAUDE_ROOT / "settings.json").read_text(encoding="utf-8"))
        self.assertEqual(0.01, settings["skillListingBudgetFraction"])
        self.assertEqual(768, settings["maxSkillDescriptionChars"])
        self.assertFalse(settings["includeGitInstructions"])

        instructions = (CLAUDE_ROOT / "CLAUDE.md").read_text(encoding="utf-8")
        self.assertLessEqual(len(instructions.encode("utf-8")), 7000)
        self.assertNotIn("@../AGENTS.md", instructions)
        self.assertNotIn("@../docs/ai/", instructions)
        self.assertIn("Subagent token discipline", instructions)

        developer = (CLAUDE_ROOT / "agents" / "velune-android-developer.md").read_text(encoding="utf-8")
        self.assertIn("tools: Read, Grep, Glob, Edit, Write, Bash, Skill", developer)
        self.assertIn("effort: high", developer)
        self.assertIn("model: inherit", developer)
        self.assertNotIn("Read `.claude/CLAUDE.md`", developer)

    def test_design_activation_phrases(self) -> None:
        for prompt in (
            "Make the Now Playing screen more premium",
            "premium",
            "modern",
            "clean",
            "cinematic",
            "less generic",
        ):
            with self.subTest(prompt=prompt):
                self.assertIn("velune-design-taste", route(prompt))

    def test_design_words_do_not_trigger_in_unrelated_contexts(self) -> None:
        for prompt in (
            "Upgrade to a modern Kotlin version",
            "Clean Gradle build outputs",
            "Integrate a premium subscription API",
        ):
            with self.subTest(prompt=prompt):
                self.assertNotIn("velune-design-taste", route(prompt))

    def test_compose_jank_uses_two_domain_skills_only(self) -> None:
        context = route("Compose jank issue")
        self.assertIn("velune-compose", context)
        self.assertIn("velune-android-performance", context)
        self.assertNotIn("velune-real-engineering", context)
        self.assertIn("max 2", context)

    def test_memory_terms_use_performance_without_generic_workflow(self) -> None:
        for prompt in (
            "RAM keeps climbing during playback",
            "Investigate native memory growth",
            "OOM after 20 minutes of music",
            "Check PSS RSS and dumpsys meminfo",
        ):
            with self.subTest(prompt=prompt):
                context = route(prompt)
                self.assertIn("velune-android-performance", context)
                self.assertNotIn("velune-real-engineering", context)

    def test_playback_allocation_growth_uses_player_and_performance(self) -> None:
        context = route("Player allocations grow on every track change")
        self.assertIn("velune-player", context)
        self.assertIn("velune-android-performance", context)
        self.assertNotIn("velune-real-engineering", context)

    def test_root_cause_memory_prompt_stays_within_phase_budget(self) -> None:
        context = route("Root cause of native memory growth during playback")
        self.assertIn("velune-player", context)
        self.assertIn("velune-android-performance", context)
        self.assertNotIn("velune-real-engineering", context)
        self.assertIn("max 2", context)

    def test_r8_defers_release_validation(self) -> None:
        context = route("R8 missing classes")
        self.assertIn("velune-r8-proguard", context)
        self.assertNotIn("velune-release-check", context)

    def test_intent_security_adds_general_security_review(self) -> None:
        context = route("Audit mutable PendingIntent handling")
        self.assertIn("velune-android-intent-security", context)
        self.assertIn("velune-security-review", context)

    def test_reverse_engineering_r8_stays_within_two_skills(self) -> None:
        context = route("Decompile this APK and recover Kotlin R8 metadata")
        self.assertIn("velune-android-reverse-engineering", context)
        self.assertIn("velune-r8-proguard", context)
        self.assertNotIn("velune-security-review", context)
        self.assertNotIn("velune-release-check", context)

    def test_reverse_engineering_without_r8_adds_security_review(self) -> None:
        context = route("Decompile this APK and inspect exposed components")
        self.assertIn("velune-android-reverse-engineering", context)
        self.assertIn("velune-security-review", context)

    def test_normal_apk_release_does_not_trigger_reverse_engineering(self) -> None:
        context = route("Build and validate the release APK")
        self.assertIn("velune-release-check", context)
        self.assertNotIn("velune-android-reverse-engineering", context)
        self.assertNotIn("velune-context-efficiency", context)

    def test_project_manager_route(self) -> None:
        context = route("Update roadmap acceptance criteria for the active phase")
        self.assertIn("Mandatory skill load", context)
        self.assertIn("velune-project-manager", context)
        self.assertNotIn("velune-real-engineering", context)

    def test_full_send_owns_its_setup_phase(self) -> None:
        for prompt, with_pstack in (
            ("full send: audit mutable PendingIntent handling", False),
            ("Full-send the playback crash fix", False),
            ("full send: update the README", True),
            ("full send: fix the playback crash and write PR description", True),
            ("vai full send su #1619", False),
            ("https://github.com/ZenoScripter/velune/issues/1619 full send", True),
            ("Fix the queue crash, full send", True),
            ("Sistema l'avvio lento, full send", False),
        ):
            with self.subTest(prompt=prompt):
                context = route(prompt, with_pstack=with_pstack)
                self.assertIn("velune-full-send", context)
                self.assertEqual(1, context.count(".agents/skills/"))
                self.assertNotIn("Selected primary workflow", context)

    def test_mentioning_full_send_does_not_start_it(self) -> None:
        for prompt in (
            "Do not full send; audit mutable PendingIntent handling",
            "Non fare full send, controlla la coda del player",
            "Update the README to explain 'full send'",
            "Update the README to document the full send workflow",
            "Full send is too slow, review the routing",
            "Fix the velune-full-send skill",
            "Read .agents/skills/velune-full-send/SKILL.md",
            "Update the README with this example:\n```\nfull send: fix playback\n```",
            "Triage this issue:\n> full send: fix playback\nfull send",
            'Document "full send: fix playback" in the README',
            'Document "Fix playback, full send, then merge" in the README',
            "Document 'Fix playback, full send, then merge' in the README",
        ):
            for with_pstack in (False, True):
                with self.subTest(prompt=prompt, with_pstack=with_pstack):
                    self.assertNotIn("skills/velune-full-send/", route(prompt, with_pstack=with_pstack))

        audit = route("Do not full send; audit mutable PendingIntent handling")
        self.assertIn("velune-android-intent-security", audit)
        self.assertIn("velune-security-review", audit)
        self.assertIn("Selected primary workflow", route("Update the README to explain 'full send'", with_pstack=True))

    def test_full_send_task_keeps_both_companion_skills(self) -> None:
        context = route("audit mutable PendingIntent handling")
        self.assertIn("velune-android-intent-security", context)
        self.assertIn("velune-security-review", context)

    def test_desktop_route(self) -> None:
        self.assertIn("velune-desktop", route("Work on the Windows Desktop mini player"))

    def test_openclaw_route_uses_only_orchestrator_and_project_manager(self) -> None:
        context = route("Delegate this Velune fix through OpenClaw")
        self.assertIn("velune-openclaw-orchestrator", context)
        self.assertIn("velune-project-manager", context)
        self.assertNotIn("velune-context-efficiency", context)

    def test_cross_domain_route_adds_engineering_coordinator(self) -> None:
        context = route("Investigate a cross-domain architecture issue across subsystems")
        self.assertIn("velune-engineering", context)
        self.assertIn("velune-real-engineering", context)
        self.assertNotIn("velune-context-efficiency", context)

    def test_pr_authoring_routes_only_terminal_phase_skills(self) -> None:
        for prompt in (
            "Open a pull request for this branch",
            "Update the PR description",
            "Apri una PR con la descrizione Velune",
        ):
            with self.subTest(prompt=prompt):
                context = route(prompt)
                self.assertIn("velune-humanizer", context)
                self.assertIn("velune-pr-review", context)
                self.assertNotIn("velune-mode", context)

    def test_installed_pstack_writing_is_single_phase(self) -> None:
        context = route("Update the PR description", with_pstack=True)
        self.assertIn("pstack unslop", context)
        self.assertNotIn("Mandatory skill load", context)
        self.assertNotIn("velune-pr-review", context)

    def test_implementation_precedes_writing_with_installed_pstack(self) -> None:
        context = route(
            "Fix the playback crash and write the PR description afterward",
            with_pstack=True,
        )
        self.assertIn("velune-player", context)
        self.assertNotIn("pstack unslop", context)
        context = route("Riscrivi il README", with_pstack=True)
        self.assertIn("pstack technical-writing", context)

    def test_command_mentions_do_not_disable_routing(self) -> None:
        prompt = "Fix the playback crash; do not use `/pstack:tdd`"
        context = route(prompt, with_pstack=True)
        self.assertIn("velune-player", context)
        self.assertNotIn("pstack tdd", context)
        self.assertIn("velune-player", route(prompt))

    def test_explicit_pstack_command_owns_only_its_phase(self) -> None:
        context = route("/pstack:tdd fix this bug", with_pstack=True)
        self.assertIn("An explicit pstack command already owns this phase", context)
        self.assertNotIn("Mandatory skill load", context)
        self.assertIn("velune-player", route("/pstack:tdd fix the playback crash"))

    def test_implementation_prompt_defers_pr_and_release_phase(self) -> None:
        context = route("VAI fix playback crash, test release APK, review and open PR")
        self.assertIn("velune-player", context)
        for deferred in (
            "velune-pr-review",
            "velune-humanizer",
            "velune-release-check",
            "velune-mode",
            "velune-context-efficiency",
        ):
            with self.subTest(skill=deferred):
                self.assertNotIn(deferred, context)


if __name__ == "__main__":
    unittest.main()
