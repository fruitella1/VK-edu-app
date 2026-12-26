# Архитектура VkApp

Приложение собрано в модуле app. [HiltApplication](../app/src/main/java/com/example/vkapp/HiltApplication.kt) подключает Hilt. [MainActivity](../app/src/main/java/com/example/vkapp/MainActivity.kt) создаёт Compose-интерфейс и передаёт модель каталога в навигацию.

## Пакеты

| Пакет | Ответственность |
| --- | --- |
| [presentation](../app/src/main/java/com/example/vkapp/presentation) | Навигация, экраны Compose, элементы интерфейса, ViewModel, состояния и события. |
| [domain](../app/src/main/java/com/example/vkapp/domain) | Модель AppInfo, контракт AppRepository и сценарии получения каталога и рейтингов. |
| [data](../app/src/main/java/com/example/vkapp/data) | Запросы Retrofit, хранение в Room, преобразование DTO и Entity, реализация репозитория и управление установкой. |
| [di](../app/src/main/java/com/example/vkapp/di) | Модули Hilt, которые предоставляют сетевые зависимости, базу, DAO и реализацию интерфейса репозитория. |

## Откуда карточка получает данные

1. При создании [AppListViewModel](../app/src/main/java/com/example/vkapp/presentation/viewmodel/AppListViewModel.kt) вызывает `repository.getApps()` напрямую. В проекте есть GetAppsUseCase, но этот вызов проходит без него.
2. [AppRepositoryImpl.getApps](../app/src/main/java/com/example/vkapp/data/repository/AppRepositoryImpl.kt) получает каталог через [AppApi](../app/src/main/java/com/example/vkapp/data/remote/AppApi.kt), преобразует DTO в AppInfo и сохраняет записи через `appDao.saveCatalog()`. Для экрана списка метод возвращает результат преобразования сетевых данных.
3. [AppNavigation](../app/src/main/java/com/example/vkapp/presentation/navigation/AppNavigation.kt) открывает карточку по строковому идентификатору appId. [AppCardViewModel](../app/src/main/java/com/example/vkapp/presentation/viewmodel/AppCardViewModel.kt) получает его из SavedStateHandle и подписывается на `repository.observeAppDetails(appId)`. Дополнительный запрос getAppById при открытии карточки не выполняется.
4. В репозитории [AppDao.observeAppById](../app/src/main/java/com/example/vkapp/data/local/AppDao.kt) возвращает `Flow<AppEntity?>` из таблицы app_table. [AppMapper](../app/src/main/java/com/example/vkapp/data/mapper/AppMapper.kt) преобразует запись в доменную модель. Если строки нет, репозиторий передаёт null.

## Как обновляется Compose

В AppCardViewModel свойство appDetails имеет тип `StateFlow<AppDetailsUiState>`. Оператор map превращает найденное приложение в Content, отсутствие записи — в NotFound. При исключении catch передаёт Error. Оператор stateIn задаёт начальное состояние Loading. Режим WhileSubscribed(5_000) сохраняет подписку ещё пять секунд после ухода последнего наблюдателя.

В AppNavigation вызовы `appDetails.collectAsStateWithLifecycle()` и `installState.collectAsStateWithLifecycle()` предоставляют Compose наблюдаемые значения. При изменении значения Compose повторно выполняет зависящую от него часть интерфейса. В ветке Content объект `details.app` передаётся в [AppCardScreen](../app/src/main/java/com/example/vkapp/presentation/screens/AppCardScreen.kt) как appInfo.

Например, при нажатии на сердце onWishListClick вызывает toggleWishList. DAO изменяет запись, Room повторяет запрос, а карточка получает обновлённый isInWishList. Иконка выбирается по этому значению.

## Как ViewModel получает зависимости

В маршруте карточки используется следующий вызов:

```kotlin
val appCardViewModel: AppCardViewModel = hiltViewModel(cardEntry)
```

ViewModel привязана к записи карточки в стеке навигации. Hilt вызывает конструктор с @Inject и передаёт три зависимости.

| Параметр | Как создаётся |
| --- | --- |
| SavedStateHandle | Предоставляется для записи маршрута и содержит аргумент appId. |
| AppRepository | [RepositoryModule](../app/src/main/java/com/example/vkapp/di/RepositoryModule.kt) через @Binds выбирает AppRepositoryImpl. |
| AppInstallManager | Hilt использует [конструктор с @Inject](../app/src/main/java/com/example/vkapp/data/install/AppInstalManager.kt). Менеджер предоставляет поток прогресса установки. |

Сам AppRepositoryImpl получает AppApi из [NetworkModule](../app/src/main/java/com/example/vkapp/di/NetworkModule.kt), [RatingApi](../app/src/main/java/com/example/vkapp/data/remote/RatingApi.kt) и AppDao из [DatabaseModule](../app/src/main/java/com/example/vkapp/di/DatabaseModule.kt).

## Источник снимков

В карточке есть важное различие между двумя выражениями.

- `appInfo.screenshots` — поле модели со списком строк. Его поддерживают мапперы и Room. В полученном каталоге сервер не прислал это поле.
- `appInfo.screenshots()` — [функция расширения](../app/src/main/java/com/example/vkapp/presentation/AppScreenShots.kt), которая по UUID выбирает локальные ресурсы drawable-nodpi. Именно её результат передаётся в галерею.

[Галерея](../app/src/main/java/com/example/vkapp/presentation/items/ScreenshotsGallery.kt) хранит выбранный индекс через rememberSaveable(appId). При null диалог закрыт. [ScreenshotViewer](../app/src/main/java/com/example/vkapp/presentation/screens/ScreenshotViewer.kt) получает индекс и обработчики переходов. Закрытие сбрасывает индекс, а карточка остаётся в стеке.

Сценарии описаны в [спецификации просмотра](../specs/screenshot-viewer.md).
