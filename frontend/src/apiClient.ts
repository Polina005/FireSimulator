
const API_BASE_URL = 'http://localhost:8080'

export async function createGuestSession() {
    const response = await fetch(`${API_BASE_URL}/api/auth/guest`, {
        method: 'POST',
    })

    const data = await response.json()

    if (!response.ok) {
        throw new Error(
            data.message || 'Не удалось создать гостевую сессию',
        )
    }

    return data
}

export async function getTemplates() {
    const response = await fetch(
        `${API_BASE_URL}/api/scenarios/templates`
    )

    if (!response.ok) {
        throw new Error('Не удалось загрузить шаблоны территории')
    }

    return response.json()
}


export type ExperimentRequest = {
    userId: number
    templateId: number
    parameters: {
        weatherConditions: {
            humidity: 'LOW' | 'NORMAL' | 'HIGH'
            temperature: 'LOW' | 'MEDIUM' | 'HIGH'
            windSpeed: number
            windDirection:
                | 'NORTH'
                | 'NORTH_EAST'
                | 'EAST'
                | 'SOUTH_EAST'
                | 'SOUTH'
                | 'SOUTH_WEST'
                | 'WEST'
                | 'NORTH_WEST'
        }
        durationHours: number
        stepMinutes: number
        variableWind: boolean
        ignitionRow: number
        ignitionColumn: number
    }
}

export async function createExperiment(request: ExperimentRequest) {
    const response = await fetch(`${API_BASE_URL}/api/experiments`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(request),
    })

    const data = await response.json()

    if (!response.ok) {
        throw new Error(
            data.message || 'Не удалось запустить моделирование',
        )
    }

    return data
}

