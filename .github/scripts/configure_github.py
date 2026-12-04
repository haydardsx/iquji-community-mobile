"""生成 GitHub 配置请求；只有显式 --apply 才写入远端。"""
import argparse
import json

from github_api import GitHub


def ruleset(name, refs, rules, bypass=()):
    return {
        "name": name, "target": "branch", "enforcement": "active",
        "bypass_actors": list(bypass),
        "conditions": {"ref_name": {"include": refs, "exclude": []}},
        "rules": rules,
    }


def configuration(app_id, reviewer_id):
    app = {"actor_id": app_id, "actor_type": "Integration", "bypass_mode": "always"}
    refs = ["refs/heads/main", "refs/heads/release/*"]
    protected = [
        {"type": "deletion"}, {"type": "non_fast_forward"}, {"type": "required_linear_history"},
        {"type": "pull_request", "parameters": {
            "dismiss_stale_reviews_on_push": True, "require_code_owner_review": False,
            "require_last_push_approval": False, "required_approving_review_count": 0,
            "required_review_thread_resolution": True, "allowed_merge_methods": ["rebase"],
        }},
        {"type": "required_status_checks", "parameters": {
            "strict_required_status_checks_policy": True,
            "do_not_enforce_on_create": True,
            "required_status_checks": [
                {"context": context, "integration_id": app_id}
                for context in ("mobile/candidate", "mobile/integration")
            ],
        }},
    ]
    requests = [{"method": "PATCH", "path": "", "body": {
        "allow_merge_commit": False, "allow_squash_merge": False, "allow_rebase_merge": True,
        "allow_auto_merge": False, "delete_branch_on_merge": False,
        "has_wiki": False, "has_issues": True,
    }}]
    # 仅 API 调度入口需要此事件；其他工作流继续遵守 GitHub 默认策略。
    requests.append({"method": "POST", "path": "actions/policies", "body": {
        "name": "Trusted pull request gate dispatcher", "enforcement": "active",
        "conditions": {"workflow_path": {
            "include": [".github/workflows/gate-request.yml"], "exclude": [],
        }},
        "rules": [{"type": "restrict_action_events", "parameters": {
            "allowed_events": ["pull_request_target", "push"],
        }}],
    }})
    for rule in (
        ruleset("Mobile protected branches", refs, protected),
        ruleset("Mobile controlled updates", refs, [{"type": "update"}], [app]),
        ruleset("Mobile release creation", ["refs/heads/release/*"], [{"type": "creation"}], [app]),
    ):
        requests.append({"method": "POST", "path": "rulesets", "body": rule})
    tag_core = ruleset("Mobile immutable version tags", ["refs/tags/v*"],
                       [{"type": "deletion"}, {"type": "update"}])
    tag_core["target"] = "tag"
    tag_create = ruleset("Mobile version tag creation", ["refs/tags/v*"],
                         [{"type": "creation"}], [app])
    tag_create["target"] = "tag"
    requests.extend({"method": "POST", "path": "rulesets", "body": rule}
                    for rule in (tag_core, tag_create))
    # 类型明确为 branch，避免同名 main tag 进入受保护环境。
    for name in ("gate-signing", "branch-management", "gate-policy-review", "gate-unprivileged",
                 "release-signing", "maven-central", "github-pages"):
        body = {"deployment_branch_policy": {"protected_branches": False,
                                              "custom_branch_policies": True}}
        if name == "gate-policy-review":
            body.update({"reviewers": [{"type": "User", "id": reviewer_id}],
                         "prevent_self_review": False})
        requests.append({"method": "PUT", "path": f"environments/{name}", "body": body})
        requests.append({"method": "POST", "path": f"environments/{name}/deployment-branch-policies",
                         "body": {"name": "main", "type": "branch"}})
    return requests


def apply(api, requests):
    # 按名称更新同一规则，重复配置不会留下冲突的旧规则。
    existing = {rule["name"]: rule["id"] for rule in api.pages("rulesets")}
    existing_policies = {}
    for page in range(1, 101):
        policies = api.repo("GET", f"actions/policies?has_parents=false&per_page=100&page={page}")["policies"]
        existing_policies.update({policy["name"]: policy["id"] for policy in policies
                                  if policy["source_type"] == "Repository"})
        if len(policies) < 100:
            break
    else:
        raise ValueError("Actions policy pagination limit exceeded")
    for request in requests:
        method, path, body = request["method"], request["path"], request["body"]
        if path == "rulesets" and body["name"] in existing:
            method, path = "PUT", f"rulesets/{existing[body['name']]}"
        if path == "actions/policies" and body["name"] in existing_policies:
            method, path = "PUT", f"actions/policies/{existing_policies[body['name']]}"
        if path.endswith("/deployment-branch-policies"):
            policies = api.repo("GET", path)["branch_policies"]
            if any(policy["name"] == "main" and policy.get("type") == "branch" for policy in policies):
                continue
        api.repo(method, path, body)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--app-id", type=int, required=True)
    parser.add_argument("--reviewer-id", type=int, required=True)
    parser.add_argument("--apply", action="store_true")
    args = parser.parse_args()
    if args.app_id < 1 or args.reviewer_id < 1:
        parser.error("IDs must be positive")
    requests = configuration(args.app_id, args.reviewer_id)
    if args.apply:
        apply(GitHub(), requests)
    else:
        print(json.dumps({"mode": "dry-run", "requests": requests}, indent=2))
