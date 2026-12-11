
import './App.css'
import { useState, useEffect } from 'react'
import {
  createGuestSession,
  getTemplates,
  createExperiment,
} from './apiClient'

type MapTemplate = {
  id: number
  name: string
  description: string
  rows: number
  columns: number
  terrain: string[][]
}

type ExperimentResult = {
  id: number
  userId: number
  templateId: number
  name: string
  burnedCells: number
  totalCells: number
  burnedPercentage: number
  helicopterSorties: number
  extinguishedCells: number
  finalMap: {
    row: number
    column: number
    terrainType: string
    fireState: 'UNBURNED' | 'BURNING' | 'BURNED' | 'EXTINGUISHED'
  }[]
  frames: (
      'UNBURNED'
      | 'BURNING'
      | 'BURNED'
      | 'EXTINGUISHED'
      )[][][]
}

function App() {
  const [isLoading, setIsLoading] = useState(false)
  const [guestMessage, setGuestMessage] = useState('')
  const [isSimulatorOpen, setIsSimulatorOpen] = useState(false)

  const [templates, setTemplates] = useState<MapTemplate[]>([])
  const [selectedTemplateId, setSelectedTemplateId] = useState<number | null>(null)
  const [templateError, setTemplateError] = useState('')
  const [ignitionCell, setIgnitionCell] = useState<{
    row: number
    column: number
  } | null>(null)
  const [humidity, setHumidity] = useState('NORMAL')
  const [temperature, setTemperature] = useState('MEDIUM')
  const [windSpeed, setWindSpeed] = useState('0')
  const [windDirection, setWindDirection] = useState('NORTH')
  const [variableWind, setVariableWind] = useState(false)
  const [durationHours, setDurationHours] = useState('1')
  const [stepMinutes, setStepMinutes] = useState('5')
  const [userId, setUserId] = useState<number | null>(null)
  const [isRunning, setIsRunning] = useState(false)
  const [simulationError, setSimulationError] = useState('')
  const [experiment, setExperiment] = useState<ExperimentResult | null>(null)
  const [currentFrame, setCurrentFrame] = useState(0)
  const [isPlaying, setIsPlaying] = useState(false)
  const [playbackSpeed, setPlaybackSpeed] = useState(500)

  useEffect(() => {
    if (!isSimulatorOpen) return

    async function loadTemplates() {
      try {
        setTemplateError('')

        const data: MapTemplate[] = await getTemplates()

        setTemplates(data)

        if (data.length > 0) {
          setSelectedTemplateId(data[0].id)
        }
      } catch (error) {
        setTemplateError(
            error instanceof Error
                ? error.message
                : 'Ошибка загрузки шаблонов'
        )
      }
    }

    loadTemplates()
  }, [isSimulatorOpen])

  useEffect(() => {
    if (!isPlaying || !experiment?.frames?.length) {
      return
    }

    if (currentFrame >= experiment.frames.length - 1) {
      setIsPlaying(false)
      return
    }

    const timer = window.setTimeout(() => {
      setCurrentFrame(frame => frame + 1)
    }, playbackSpeed)

    return () => window.clearTimeout(timer)
  }, [isPlaying, currentFrame, playbackSpeed, experiment])

  async function handleStartSimulation() {
    if (!userId) {
      setSimulationError('Не удалось определить пользователя. Создайте гостевую сессию заново.')
      return
    }

    if (!selectedTemplate || !ignitionCell) {
      setSimulationError('Сначала выберите очаг возгорания на карте.')
      return
    }

    setIsRunning(true)
    setSimulationError('')

    try {
      const result = await createExperiment({
        userId,
        templateId: selectedTemplate.id,
        parameters: {
          weatherConditions: {
            humidity: humidity as 'LOW' | 'NORMAL' | 'HIGH',
            temperature: temperature as 'LOW' | 'MEDIUM' | 'HIGH',
            windSpeed: Number(windSpeed),
            windDirection: windDirection as
                | 'NORTH'
                | 'NORTH_EAST'
                | 'EAST'
                | 'SOUTH_EAST'
                | 'SOUTH'
                | 'SOUTH_WEST'
                | 'WEST'
                | 'NORTH_WEST',
          },
          durationHours: Number(durationHours),
          stepMinutes: Number(stepMinutes),
          variableWind,
          ignitionRow: ignitionCell.row,
          ignitionColumn: ignitionCell.column,
        },
      })

      setExperiment(result)
      setCurrentFrame(0)
      setIsPlaying(true)
      console.log('Результат моделирования:', result)
    } catch (error) {
      setSimulationError(
          error instanceof Error
              ? error.message
              : 'Не удалось запустить моделирование.',
      )
    } finally {
      setIsRunning(false)
    }
  }

  async function handleGuestAccess() {
    setIsLoading(true)
    setGuestMessage('')

    try {
      const session = await createGuestSession()
      const receivedUserId = Number(session.userId ?? session.id)

      if (!Number.isInteger(receivedUserId) || receivedUserId <= 0) {
        throw new Error('Сервер не вернул корректный ID пользователя.')
      }

      setUserId(receivedUserId)

      sessionStorage.setItem(
          'fireSimulator.guestSession',
          JSON.stringify(session)
      )

      console.log('Гостевая сессия:', session)

      setGuestMessage('Гостевая сессия успешно создана.')
      setIsSimulatorOpen(true)
    } catch (error) {
      console.error('Ошибка входа:', error)

      setGuestMessage(
          error instanceof Error
              ? error.message
              : 'Не удалось подключиться к серверу.'
      )
    } finally {
      setIsLoading(false)
    }
  }

  const selectedTemplate = templates.find(
      (template) => template.id === selectedTemplateId
  )

  const terrainNames: Record<string, string> = {
    CONIFEROUS_FOREST: 'Хвойный лес',
    DECIDUOUS_FOREST: 'Лиственный лес',
    MIXED_FOREST: 'Смешанный лес',
    CLEARING: 'Поляна',
    SWAMP: 'Болото',
    WATER: 'Вода'
  }

  return (
      isSimulatorOpen ? (
          <main className="app simulator-page">

            <header className="workspace-header">
              <div className="brand">
                <div className="brand-mark">
                  <span>F</span>
                </div>

                <div>
                  <div className="brand-name">FIRE SIMULATOR</div>
                  <div className="brand-caption">
                    СИСТЕМА МОДЕЛИРОВАНИЯ
                  </div>
                </div>
              </div>

              <div className="workspace-header-right">
                <span className="status-dot"></span>
                Гостевой режим

                <button
                    className="workspace-exit"
                    onClick={() => setIsSimulatorOpen(false)}
                >
                  На главную
                </button>
              </div>
            </header>

            <div className="workspace">

              <aside className="workspace-sidebar">

                <div className="sidebar-heading">
                  <span className="sidebar-eyebrow">УПРАВЛЕНИЕ</span>
                  <h1>Новый эксперимент</h1>
                  <p>Настройте территорию и параметры моделирования.</p>
                </div>


                <div className="control-section">
                  <div className="control-label">Погодные условия</div>

                  <label className="control-label" htmlFor="humidity">Влажность</label>
                  <select
                      id="humidity"
                      className="workspace-select"
                      value={humidity}
                      onChange={(e) => setHumidity(e.target.value)}
                  >
                    <option value="LOW">Низкая</option>
                    <option value="NORMAL">Нормальная</option>
                    <option value="HIGH">Высокая</option>
                  </select>

                  <label className="control-label" htmlFor="temperature" style={{ marginTop: 14 }}>
                    Температура
                  </label>
                  <select
                      id="temperature"
                      className="workspace-select"
                      value={temperature}
                      onChange={(e) => setTemperature(e.target.value)}
                  >
                    <option value="LOW">Низкая</option>
                    <option value="MEDIUM">Средняя</option>
                    <option value="HIGH">Высокая</option>
                  </select>

                  <label className="control-label" htmlFor="wind-speed" style={{ marginTop: 14 }}>
                    Скорость ветра
                  </label>
                  <select
                      id="wind-speed"
                      className="workspace-select"
                      value={windSpeed}
                      onChange={(e) => setWindSpeed(e.target.value)}
                  >
                    <option value="0">0 м/с</option>
                    <option value="5">5 м/с</option>
                    <option value="10">10 м/с</option>
                    <option value="20">20 м/с</option>
                  </select>

                  <label className="control-label" htmlFor="wind-direction" style={{ marginTop: 14 }}>
                    Направление ветра
                  </label>
                  <select
                      id="wind-direction"
                      className="workspace-select"
                      value={windDirection}
                      onChange={(e) => setWindDirection(e.target.value)}
                  >
                    <option value="NORTH">Север</option>
                    <option value="NORTHEAST">Северо-восток</option>
                    <option value="EAST">Восток</option>
                    <option value="SOUTHEAST">Юго-восток</option>
                    <option value="SOUTH">Юг</option>
                    <option value="SOUTHWEST">Юго-запад</option>
                    <option value="WEST">Запад</option>
                    <option value="NORTHWEST">Северо-запад</option>
                  </select>

                  <label className="variable-wind-control">
                    <input
                        type="checkbox"
                        checked={variableWind}
                        onChange={(e) => setVariableWind(e.target.checked)}
                    />
                    Переменный ветер
                  </label>
                  <p className="sidebar-hint">
                    Направление ветра будет случайно меняться на каждом шаге.
                    Скорость останется неизменной.
                  </p>
                </div>

                <div className="sidebar-divider"></div>

                <div className="control-section">
                  <div className="control-label">Параметры моделирования</div>

                  <label className="control-label" htmlFor="duration">Продолжительность</label>
                  <select
                      id="duration"
                      className="workspace-select"
                      value={durationHours}
                      onChange={(e) => setDurationHours(e.target.value)}
                  >
                    <option value="1">1 час</option>
                    <option value="3">3 часа</option>
                    <option value="6">6 часов</option>
                    <option value="12">12 часов</option>
                  </select>

                  <label className="control-label" htmlFor="step" style={{ marginTop: 14 }}>
                    Шаг моделирования
                  </label>
                  <select
                      id="step"
                      className="workspace-select"
                      value={stepMinutes}
                      onChange={(e) => setStepMinutes(e.target.value)}
                  >
                    <option value="1">1 минута</option>
                    <option value="5">5 минут</option>
                    <option value="10">10 минут</option>
                  </select>
                </div>

                <div className="sidebar-divider"></div>


                <div className="sidebar-divider"></div>

                <div className="control-section">
                  <div className="control-label">Инструменты карты</div>

                  <div className="tool-list">
                    <button className="tool-button" disabled>
                      <span className="tool-icon">⌖</span>
                      <span>
                    <strong>Выбрать очаг</strong>
                    <small>Размещение начала пожара</small>
                  </span>
                      <span className="tool-soon">Скоро</span>
                    </button>

                    <button className="tool-button" disabled>
                      <span className="tool-icon">✎</span>
                      <span>
                    <strong>Редактировать карту</strong>
                    <small>Изменение типов местности</small>
                  </span>
                      <span className="tool-soon">Скоро</span>
                    </button>

                    <button
                        className="tool-button"
                        onClick={() => {
                          setExperiment(null)
                          setCurrentFrame(0)
                          setIsPlaying(false)
                          setIgnitionCell(null)
                          setSimulationError('')
                        }}
                    >
                      <span className="tool-icon">↻</span>
                      <span>
        <strong>Новый эксперимент</strong>
        <small>Сброс результатов и выбор нового очага</small>
    </span>
                    </button>
                  </div>
                </div>

                <div className="sidebar-divider"></div>

                <div className="control-section">
                  <div className="control-label">Погодные условия</div>

                  <div className="setting-preview">
                    <span>Влажность</span>
                    <strong>Нормальная</strong>
                  </div>

                  <div className="setting-preview">
                    <span>Температура</span>
                    <strong>Средняя</strong>
                  </div>

                  <div className="setting-preview">
                    <span>Скорость ветра</span>
                    <strong>0 м/с</strong>
                  </div>

                  <p className="sidebar-hint">
                    Настройки погоды подключим следующим этапом.
                  </p>
                </div>

                <div className="sidebar-divider"></div>

                <div className="control-section">
                  <div className="control-label">Тушение пожара</div>

                  <button className="tool-button" disabled>
                    <span className="tool-icon">✈</span>
                    <span>
                  <strong>Вызвать вертолёт</strong>
                  <small>Воздушное тушение</small>
                </span>
                    <span className="tool-soon">Скоро</span>
                  </button>
                </div>

                <div className="sidebar-bottom">
                  <span>FIRE SIMULATOR</span>
                  <small>Учебная модель распространения пожаров</small>
                </div>

              </aside>

              <section className="workspace-main">

                <div className="map-header">
                  <div>
                <span className="sidebar-eyebrow">
                  ВИЗУАЛИЗАЦИЯ ТЕРРИТОРИИ
                </span>

                    <h2>Карта местности</h2>

                    <p>
                      {selectedTemplate
                          ? selectedTemplate.name
                          : 'Выберите шаблон территории'}
                    </p>
                  </div>

                  <div className="map-dimensions">
                    <strong>30 × 30</strong>
                    <span>900 клеток</span>
                  </div>
                </div>

                <div className="map-card">

                  {selectedTemplate ? (
                      <div className="map-grid">
                        {selectedTemplate.terrain.flatMap((row, rowIndex) =>
                            row.map((cell, colIndex) => {
                              const terrain = cell

                              const fireState =
                                  experiment?.frames?.[currentFrame]?.[rowIndex]?.[colIndex]
                                  ?? experiment?.finalMap?.find(
                                      item =>
                                          item.row === rowIndex &&
                                          item.column === colIndex,
                                  )?.fireState
                                  ?? 'UNBURNED'

                              const isIgnition =
                                  !experiment &&
                                  ignitionCell?.row === rowIndex &&
                                  ignitionCell?.column === colIndex

                              const isWater = terrain === 'WATER'

                              return (
                                  <div
                                      key={`${rowIndex}-${colIndex}`}
                                      className={`map-cell terrain-${terrain} ${
                                          experiment
                                              ? `fire-${fireState}`
                                              : isIgnition
                                                  ? 'map-cell-ignition'
                                                  : ''
                                      }`}
                                      title={
                                          `Строка ${rowIndex + 1}, столбец ${colIndex + 1}: ` +
                                          (terrainNames[terrain] ?? terrain) +
                                          (fireState === 'BURNING' ? ' — горит' : '') +
                                          (fireState === 'BURNED' ? ' — выгорело' : '') +
                                          (fireState === 'EXTINGUISHED' ? ' — потушено' : '')
                                      }
                                      onClick={() => {
                                        if (isWater || experiment) return

                                        setIgnitionCell({
                                          row: rowIndex,
                                          column: colIndex,
                                        })
                                      }}
                                      style={{
                                        cursor: isWater || experiment
                                            ? 'not-allowed'
                                            : 'pointer',
                                      }}
                                  />
                              )
                            }),
                        )}
                      </div>
                  ) : (
                      <div className="map-loading">
                        {templateError
                            ? 'Не удалось загрузить карту.'
                            : 'Загрузка карты территории...'}
                      </div>
                  )}

                </div>

                <div className="map-legend">
                  <div className="legend-heading">ТИПЫ МЕСТНОСТИ</div>

                  <div className="legend-items">
                    <div className="legend-item">
                      <span className="legend-color terrain-CONIFEROUS_FOREST"></span>
                      Хвойный лес
                    </div>

                    <div className="legend-item">
                      <span className="legend-color terrain-DECIDUOUS_FOREST"></span>
                      Лиственный лес
                    </div>

                    <div className="legend-item">
                      <span className="legend-color terrain-MIXED_FOREST"></span>
                      Смешанный лес
                    </div>

                    <div className="legend-item">
                      <span className="legend-color terrain-CLEARING"></span>
                      Поляна
                    </div>

                    <div className="legend-item">
                      <span className="legend-color terrain-SWAMP"></span>
                      Болото
                    </div>

                    <div className="legend-item">
                      <span className="legend-color terrain-WATER"></span>
                      Вода
                    </div>
                  </div>
                </div>
                {experiment && experiment.frames && experiment.frames.length > 0 && (
                    <div className="playback-controls">
                      <button
                          onClick={() => setIsPlaying(!isPlaying)}
                      >
                        {isPlaying ? 'Пауза' : 'Продолжить'}
                      </button>

                      <button
                          onClick={() => {
                            setIsPlaying(false)
                            setCurrentFrame(0)
                          }}
                      >
                        Сначала
                      </button>

                      <label>
                        Скорость:
                        <select
                            value={playbackSpeed}
                            onChange={event =>
                                setPlaybackSpeed(Number(event.target.value))
                            }
                        >
                          <option value={1000}>Медленно</option>
                          <option value={500}>Нормально</option>
                          <option value={200}>Быстро</option>
                        </select>
                      </label>

                      <span>
            Кадр: {currentFrame + 1} / {experiment.frames.length}
        </span>
                    </div>
                )}
                {experiment && (
                    <div className="simulation-results">
                      <h3>Результаты моделирования</h3>

                      <div>Эксперимент № {experiment.id}</div>
                      <div>Выгоревших клеток: {experiment.burnedCells}</div>
                      <div>Процент выгорания: {experiment.burnedPercentage}%</div>
                      <div>Всего клеток: {experiment.totalCells}</div>
                      <div>Вызовов вертолёта: {experiment.helicopterSorties}</div>
                      <div>Потушено клеток: {experiment.extinguishedCells}</div>
                    </div>
                )}
                <div className="simulation-footer">
                  <div>
                    <span className="simulation-status-dot"></span>
                    Эксперимент не запущен
                  </div>

                  <button
                      className="simulation-start"
                      onClick={handleStartSimulation}
                      disabled={isRunning || !ignitionCell || !selectedTemplate}
                  >
                    {isRunning ? 'Выполняется моделирование...' : 'Запустить симуляцию'}
                  </button>

                  {simulationError && (
                      <div className="simulation-error">
                        {simulationError}
                      </div>
                  )}
                </div>

              </section>
            </div>
          </main>
      ) : (
          <main className="app">

            <header className="header">
              <div className="brand">
                <div className="brand-mark">
                  <span>F</span>
                </div>

                <div>
                  <div className="brand-name">FIRE SIMULATOR</div>
                  <div className="brand-caption">
                    СИСТЕМА МОДЕЛИРОВАНИЯ
                  </div>
                </div>
              </div>
            </header>

            <section className="hero">
              <div className="hero-content">

                <h1>
                  Моделирование
                  <br />
                  <span>распространения</span>
                  <br />
                  лесных пожаров
                </h1>

                <p className="hero-description">
                  Инструмент для исследования динамики лесных пожаров.
                  Создавайте сценарии, задавайте погодные параметры,
                  наблюдайте распространение огня и оценивайте
                  эффективность мер по тушению.
                </p>

                <div className="hero-actions">
                  <button className="button-primary">
                    Войти в систему
                    <span>→</span>
                  </button>

                  <button
                      className="button-secondary"
                      onClick={handleGuestAccess}
                      disabled={isLoading}
                  >
                    {isLoading
                        ? 'Подключение...'
                        : 'Продолжить как гость'}
                  </button>
                </div>

                {guestMessage && (
                    <p className="guest-message" role="status">
                      {guestMessage}
                    </p>
                )}

                <div className="access-note">
                  Зарегистрированные пользователи могут сохранять
                  и сравнивать результаты экспериментов.
                </div>
              </div>

              <div className="visual-panel">
                <div className="panel-top">
                  <span>МОДЕЛЬ ТЕРРИТОРИИ</span>
                  <span className="panel-indicator">DEMO / 01</span>
                </div>

                <div className="forest-visual">
                  <div className="terrain-grid">
                    {Array.from({ length: 100 }, (_, index) => {
                      const row = Math.floor(index / 10)
                      const col = index % 10

                      const terrain =
                          (row + col) % 7 === 0 ? 2 :
                              (row * 3 + col) % 5 === 0 ? 1 :
                                  (row + col * 2) % 4 === 0 ? 3 : 0

                      return (
                          <div
                              key={index}
                              className={`terrain-cell terrain-${terrain}`}
                          />
                      )
                    })}
                  </div>

                  <div className="map-overlay">
                    <span className="map-coordinate">30 × 30</span>
                    <span className="map-caption">ДЕМО-КАРТА</span>
                  </div>
                </div>

                <div className="panel-bottom">
                  <div>
                    <span className="metric-value">30 × 30</span>
                    <span className="metric-label">Размер модели</span>
                  </div>

                  <div>
                    <span className="metric-value">06</span>
                    <span className="metric-label">Типов местности</span>
                  </div>

                  <div>
                    <span className="metric-value">08</span>
                    <span className="metric-label">Направлений ветра</span>
                  </div>
                </div>
              </div>
            </section>

            <section className="features">
              <div className="section-heading">
                <span>ВОЗМОЖНОСТИ СИСТЕМЫ</span>
                <span>01 — 03</span>
              </div>

              <div className="feature-grid">
                <article className="feature">
                  <div className="feature-number">01</div>
                  <h2>Создание сценария</h2>
                  <p>
                    Выбор типа местности, настройка карты
                    и параметров окружающей среды.
                  </p>
                </article>

                <article className="feature">
                  <div className="feature-number">02</div>
                  <h2>Моделирование пожара</h2>
                  <p>
                    Пошаговое исследование распространения
                    огня с учётом ветра и влажности.
                  </p>
                </article>

                <article className="feature">
                  <div className="feature-number">03</div>
                  <h2>Анализ результатов</h2>
                  <p>
                    Статистика состояний территории,
                    оценка выгоревшей площади и тушения.
                  </p>
                </article>
              </div>
            </section>

            <footer className="footer">
              <span>FIRE SIMULATOR</span>
              <span>Учебная система моделирования лесных пожаров</span>
              <span>2026</span>
            </footer>
          </main>
      )
  )
}

export default App
