"use client"

import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from "react"

const WORKSPACE_KEY = "coderobo.workspaceId"
const PROJECT_KEY = "coderobo.projectId"

type Selection = {
  workspaceId: string | null
  projectId: string | null
  ready: boolean
  setWorkspaceId: (id: string) => void
  setProjectId: (id: string) => void
  clearSelection: () => void
}

const SelectionContext = createContext<Selection | null>(null)

export function SelectionProvider({ children }: { children: ReactNode }) {
  const [workspaceId, setWorkspaceIdState] = useState<string | null>(null)
  const [projectId, setProjectIdState] = useState<string | null>(null)
  const [ready, setReady] = useState(false)

  useEffect(() => {
    setWorkspaceIdState(window.localStorage.getItem(WORKSPACE_KEY))
    setProjectIdState(window.localStorage.getItem(PROJECT_KEY))
    setReady(true)
  }, [])

  const setWorkspaceId = useCallback((id: string) => {
    setWorkspaceIdState(id)
    window.localStorage.setItem(WORKSPACE_KEY, id)
  }, [])

  const setProjectId = useCallback((id: string) => {
    setProjectIdState(id)
    window.localStorage.setItem(PROJECT_KEY, id)
  }, [])

  const clearSelection = useCallback(() => {
    setWorkspaceIdState(null)
    setProjectIdState(null)
    window.localStorage.removeItem(WORKSPACE_KEY)
    window.localStorage.removeItem(PROJECT_KEY)
  }, [])

  return (
    <SelectionContext.Provider value={{ workspaceId, projectId, ready, setWorkspaceId, setProjectId, clearSelection }}>
      {children}
    </SelectionContext.Provider>
  )
}

export function useSelection() {
  const value = useContext(SelectionContext)
  if (!value) throw new Error("useSelection must be used inside SelectionProvider")
  return value
}
