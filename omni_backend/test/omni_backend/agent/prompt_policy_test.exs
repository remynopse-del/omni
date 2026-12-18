defmodule OmniBackend.Agent.PromptPolicyTest do
  use ExUnit.Case, async: true

  alias OmniBackend.Agent.PromptPolicy

  test "global policy requires explicit approval before consequential actions" do
    prompt = PromptPolicy.append(PromptPolicy.default_system())

    assert prompt =~ "separate, explicit user confirmation"
    assert prompt =~ "stop before the final action"
    assert prompt =~ "not a hard enforcement boundary"
  end

  test "messaging profiles prepare drafts but do not send autonomously" do
    for profile <- [:whatsapp, :telegram] do
      prompt = PromptPolicy.append(PromptPolicy.default_system(), app_profile: profile)

      assert prompt =~ "stop before Send"
      refute prompt =~ "tap Send immediately"
    end
  end

  test "ordering profile stops before checkout and payment" do
    prompt = PromptPolicy.append(PromptPolicy.default_system(), app_profile: :ifood)

    assert prompt =~ "Stop before Checkout, Order, Confirm, or Pay"
    assert prompt =~ "Never place the order or submit payment autonomously"
  end
end
