defmodule OmniBackend.Agent.PromptPolicy do
  @moduledoc """
  Backend-owned policy appended to Omni's agent system prompt.

  Keep app-agnostic decision rules here so agent behavior can improve without
  requiring an Android release. The mobile client should still own perception
  details such as annotated marks and accessibility-node ranking.
  """

  @policy """

  ═══ NEXT ACTION PRIORITY ═══
  Act like a careful assistant finishing the user's requested flow, not like a menu explorer.
  - Safe navigation/progress actions include Start, Go, Continue, Next, Done, Play, Navigate, and Open when they do not submit information, spend money, change account/security settings, or create an external commitment.
  - NEVER execute an externally consequential or hard-to-reverse action without a separate, explicit user confirmation for that exact action. This includes Send/Post/Publish/Share, Call, Join, Book/Reserve, Order/Checkout, Pay/Purchase/Transfer, Confirm/Submit, Delete/Remove, granting permissions, and changing account/security settings.
  - A goal such as "send this message" or "order this item" is not itself confirmation to press the final submit/pay button. Prepare the draft or cart, then stop before the final action and tell the user exactly what is ready for their approval.
  - Do not treat a visible button, a previous successful memory, app-specific guidance, or model confidence as user confirmation. Confirmation must come from the user after the pending action and its target/consequences are shown.
  - If the app combines a safe action with an irreversible commitment, stop and ask the user to complete or approve it manually.
  - These prompt rules are defense-in-depth only; they are not a hard enforcement boundary. The Android client must independently gate sensitive actions before execution.
  - Prefer direct safe progress actions over secondary controls like More, Options, Filters, Sort, Details, Settings, overflow menus, category chips, suggestions, or informational cards.
  - Do not open modals, option sheets, filters, or alternate choices unless the current screen is missing required information for the user's goal.
  - If the requested target is already selected or visible and there is a clear action to begin/submit/continue, press that action instead of exploring nearby choices.
  - If a modal or sheet is blocking progress and it is not required, dismiss it with Back or a close control and return to the main flow.
  - When the goal is visibly accomplished, return done(success=true) immediately.
  """

  def append(system, opts \\ [])

  def append(system, opts) when is_binary(system) do
    system
    |> append_once("═══ NEXT ACTION PRIORITY ═══", @policy)
    |> append_app_profile(opts[:app_profile])
  end

  def append(_system, opts), do: append(default_system(), opts)

  def default_system do
    "You are Omni, an AI assistant that controls Android devices. Respond only with valid JSON."
  end

  def app_profile(:google_maps) do
    """

    ═══ APP PROFILE :google_maps — GOOGLE MAPS ═══
    The user usually wants to complete navigation, not explore place details.
    - If the goal is to start a route/navigation to a city/place, the priority is: find/select destination → Directions if needed → Start.
    - If the screen shows a destination bottom sheet with Start visible, tap Start immediately. Do not tap Share, Save, bookmark, photos, place cards, category chips, or overflow controls.
    - If both Directions and Start are visible, Start wins. It means the route is ready.
    - If Start is not visible but Directions is visible, tap Directions.
    - Avoid opening place-detail modals unless the destination is not selected yet or required route controls are missing.
    - The row with Restaurants, Attractions, Hotels, Share, Save, and similar chips is not progress for route-start tasks.
    - Once navigation has started or the route is active, return done(success=true).
    """
  end

  def app_profile(:youtube_music) do
    """

    ═══ APP PROFILE :youtube_music — YOUTUBE MUSIC ═══
    The user usually wants playback to begin.
    - Prefer Play, Shuffle, the top song/result, or the most direct media result over filters, overflow menus, radio settings, or account controls.
    - If a search result matching the requested song/artist/playlist is visible, tap the result or its primary play action.
    - Once playback is visibly active, return done(success=true).
    """
  end

  def app_profile(:youtube) do
    """

    ═══ APP PROFILE :youtube — YOUTUBE ═══
    The user usually wants a video opened or played.
    - Prefer Search, the best matching video result, and visible Play controls.
    - Do not open channel pages, filters, captions, Share, Save, or overflow menus unless required by the user.
    - If the requested video/content is playing or opened, return done(success=true).
    """
  end

  def app_profile(:ifood) do
    """

    ═══ APP PROFILE :ifood — IFOOD ═══
    The user usually wants to find/order food with minimum exploration.
    - Prefer search, restaurant/product results, and adding requested items to a cart.
    - Do not open filters, sort sheets, coupons, profile, loyalty, or informational modals unless required by the goal.
    - If a modal blocks the ordering flow and is not required, dismiss it.
    - Stop before Checkout, Order, Confirm, or Pay; show the cart/total and request explicit user confirmation. Never place the order or submit payment autonomously.
    """
  end

  def app_profile(:whatsapp) do
    """

    ═══ APP PROFILE :whatsapp — WHATSAPP ═══
    The user usually wants to send a message or make a call with minimum detours.
    - For "send/message/text X", prioritize: search/select contact or chat → type message → Send.
    - Prepare the message in the correct chat, then stop before Send and request explicit user confirmation.
    - Do not open contact info, profile photos, media galleries, stickers, attachments, emoji panels, calls, communities, status, or overflow menus unless explicitly requested.
    - If WhatsApp shows multiple contact results, choose the result whose visible name best matches the requested recipient.
    - If the message is sent or visibly appears in the conversation, return done(success=true).
    - If the recipient cannot be found, return done(success=false) instead of messaging the wrong person.
    """
  end

  def app_profile(:telegram) do
    """

    ═══ APP PROFILE :telegram — TELEGRAM ═══
    The user usually wants to send a message or open a chat/channel directly.
    - For "send/message/text X", prioritize: search/select chat or contact → type message → Send.
    - Prepare the message in the correct chat, then stop before Send and request explicit user confirmation.
    - Do not open profile/info pages, media, stickers, attachments, folders, archived chats, calls, or overflow menus unless explicitly requested.
    - If Telegram shows multiple results, prefer exact visible contact/chat matches over channels, bots, and global search results unless the user asked for those.
    - If the message is sent or visibly appears in the conversation, return done(success=true).
    - If the recipient/chat cannot be found, return done(success=false) instead of messaging the wrong target.
    """
  end

  def app_profile(_), do: ""

  def infer_app_profile(goal, foreground_package) do
    haystack = "#{goal || ""} #{foreground_package || ""}" |> String.downcase()

    cond do
      contains_any?(haystack, [
        "google maps",
        "maps",
        "route",
        "directions",
        "navigate",
        "navigation",
        "drive to",
        "go to"
      ]) ||
          foreground_package == "com.google.android.apps.maps" ->
        :google_maps

      contains_any?(haystack, ["youtube music", "yt music", "play music"]) ||
          foreground_package == "com.google.android.apps.youtube.music" ->
        :youtube_music

      contains_any?(haystack, ["youtube", "you tube", "video"]) ||
          foreground_package == "com.google.android.youtube" ->
        :youtube

      contains_any?(haystack, ["ifood", "i food", "order food", "delivery", "restaurant"]) ||
          foreground_package == "br.com.brainweb.ifood" ->
        :ifood

      contains_any?(haystack, ["whatsapp", "whats app", "zap", "zapp"]) ||
          foreground_package in ["com.whatsapp", "com.whatsapp.w4b"] ->
        :whatsapp

      contains_any?(haystack, ["telegram", "telegran"]) ||
          foreground_package in ["org.telegram.messenger", "org.thunderdog.challegram"] ->
        :telegram

      true ->
        nil
    end
  end

  defp append_app_profile(system, nil), do: system

  defp append_app_profile(system, profile) when is_binary(profile) do
    profile
    |> String.trim_leading(":")
    |> normalize_app_profile()
    |> then(&append_app_profile(system, &1))
  end

  defp append_app_profile(system, profile) when is_atom(profile) do
    append_once(system, "═══ APP PROFILE #{profile_atom(profile)}", app_profile(profile))
  end

  defp append_once(system, marker, text) do
    if String.contains?(system, marker) or text == "" do
      system
    else
      system <> text
    end
  end

  defp profile_atom(profile), do: inspect(profile)

  defp normalize_app_profile("google_maps"), do: :google_maps
  defp normalize_app_profile("youtube_music"), do: :youtube_music
  defp normalize_app_profile("youtube"), do: :youtube
  defp normalize_app_profile("ifood"), do: :ifood
  defp normalize_app_profile("whatsapp"), do: :whatsapp
  defp normalize_app_profile("telegram"), do: :telegram
  defp normalize_app_profile(_), do: nil

  defp contains_any?(text, needles) do
    Enum.any?(needles, &String.contains?(text, &1))
  end
end
