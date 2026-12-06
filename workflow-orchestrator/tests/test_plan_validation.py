import pytest
from app.graph import _validate_plan

def test_valid_plan_is_accepted():
    raw = {
        "title": "Review feature",
        "summary": "Analyze and validate a feature",
        "steps": [
            {"key": "requirements", "name": "Analyze requirements", "agent_key": "requirements-analyst",
             "instruction": "Extract functional and non-functional requirements", "depends_on": [], "max_attempts": 2},
            {"key": "qa", "name": "Validate requirements", "agent_key": "qa-validator",
             "instruction": "Review requirements for ambiguity", "depends_on": ["requirements"], "max_attempts": 2}
        ]
    }
    assert len(_validate_plan(raw)["steps"]) == 2

def test_forward_dependency_is_rejected():
    raw = {
        "title": "Bad plan", "summary": "Invalid dependency",
        "steps": [
            {"key": "a", "name": "A", "agent_key": "a", "instruction": "Do A", "depends_on": ["b"]},
            {"key": "b", "name": "B", "agent_key": "b", "instruction": "Do B", "depends_on": []}
        ]
    }
    with pytest.raises(ValueError):
        _validate_plan(raw)

def test_duplicate_step_key_is_rejected():
    base = {"key": "same", "name": "Step", "agent_key": "agent", "instruction": "Work", "depends_on": []}
    raw = {"title": "Duplicate", "summary": "Bad", "steps": [base, {**base}]}
    with pytest.raises(ValueError):
        _validate_plan(raw)
