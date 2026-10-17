from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
core = ROOT / "core/src/main/kotlin/com/masrofy/core"
app = ROOT / "app/src/main/java/com/masrofy/app"

required = [
    core / "data/MasrofyRepository.kt",
    core / "usecase/ExpenseUseCases.kt",
    app / "data/repository/RoomMasrofyRepository.kt",
    app / "ui/state/MasrofyUiState.kt",
    app / "ui/state/MasrofyViewModel.kt",
    app / "ui/state/MasrofyViewModelFactory.kt",
]
for path in required:
    if not path.exists():
        raise SystemExit(f"Missing K3 file: {path}")

repo = (core / "data/MasrofyRepository.kt").read_text()
for token in ["observeState(): Flow<MasrofyState>", "replaceState(state: MasrofyState)", "updateState(transform: (MasrofyState) -> MasrofyState)"]:
    if token not in repo:
        raise SystemExit(f"Repository contract missing: {token}")

room = (app / "data/repository/RoomMasrofyRepository.kt").read_text()
for token in ["withWriteTransaction", "updateState(transform", "persistDeltaInTransaction", "StateValidator.validate"]:
    if token not in room:
        raise SystemExit(f"Room repository missing: {token}")

update_block = room[room.index("override suspend fun updateState"):room.index("private suspend fun writeFullStateInTransaction")]
if "deleteAll()" in update_block:
    raise SystemExit("updateState must not rewrite/delete the full database")

vm = (app / "ui/state/MasrofyViewModel.kt").read_text()
for token in ["viewModelScope", "StateFlow", "initializeIfNeeded", "collectLatest"]:
    if token not in vm:
        raise SystemExit(f"ViewModel missing: {token}")

build = (ROOT / "app/build.gradle.kts").read_text()
if 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.11.0' not in build:
    raise SystemExit("Lifecycle ViewModel dependency missing")

print("K3 structure audit: PASS")
