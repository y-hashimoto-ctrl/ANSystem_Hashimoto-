import { useCallback, useEffect, useState } from "react";
import type { FormEvent } from "react";
import { api, initializeCsrf } from "./api";
import type { DemoUser, Notice, NoticeFilter, User } from "./api";

type Page = "list" | "register";
const roleLabels: Record<string, string> = {
  EMPLOYEE: "社員",
  TEAM_LEAD: "リーダー/チーフ",
  MANAGER: "マネージャー",
  HEAD_OFFICE: "本社営業",
  PRESIDENT: "社長",
};

export default function App() {
  const [user, setUser] = useState<User | null>(null);
  const [demoUsers, setDemoUsers] = useState<DemoUser[]>([]);
  const [selectedDemo, setSelectedDemo] = useState("");
  const [page, setPage] = useState<Page>("list");
  const [notices, setNotices] = useState<Notice[]>([]);
  const [filter, setFilter] = useState<NoticeFilter>({});
  const [appliedFilter, setAppliedFilter] = useState<NoticeFilter>({});
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  const loadNotices = useCallback(async () => {
    setBusy(true);
    setError("");
    try {
      setNotices(await api.notices(appliedFilter));
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "一覧を取得できません");
    } finally {
      setBusy(false);
    }
  }, [appliedFilter]);

  useEffect(() => {
    void (async () => {
      try {
        await initializeCsrf();
        const users = await api.demoUsers();
        setDemoUsers(users);
        setSelectedDemo(users[0]?.userKey ?? "");
        try {
          setUser(await api.me());
        } catch {
          setUser(null);
        }
      } catch (reason) {
        setError(reason instanceof Error ? reason.message : "初期化に失敗しました");
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  useEffect(() => {
    if (user && page === "list") void loadNotices();
  }, [user, page, loadNotices]);

  async function login(event: FormEvent) {
    event.preventDefault();
    setError("");
    try {
      setUser(await api.login(selectedDemo));
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "ログインできません");
    }
  }

  async function logout() {
    try {
      await api.logout();
      setUser(null);
      setNotices([]);
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "ログアウトできません");
    }
  }

  async function register(input: Parameters<typeof api.createNotice>[0]) {
    setBusy(true);
    setError("");
    try {
      await api.createNotice(input);
      setPage("list");
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "登録できません");
    } finally {
      setBusy(false);
    }
  }

  async function exportCsv() {
    try {
      await api.exportNotices(appliedFilter);
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "出力できません");
    }
  }

  if (loading) return <main className="center"><p>読み込み中...</p></main>;
  if (!user) {
    return (
      <main className="login-wrap">
        <form className="login-card" onSubmit={login}>
          <div className="brand-mark">勤</div>
          <h1>勤怠連絡システム</h1>
          <p>遅刻連絡のデモアカウントを選択してください。</p>
          <label htmlFor="demoUser">デモユーザー</label>
          <select id="demoUser" value={selectedDemo} onChange={(event) => setSelectedDemo(event.target.value)}>
            {demoUsers.map((demo) => <option key={demo.userKey} value={demo.userKey}>{demo.label}</option>)}
          </select>
          <button className="button primary wide" disabled={!selectedDemo}>ログイン</button>
        </form>
        {error && <p className="toast error">{error}</p>}
      </main>
    );
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <a className="brand" href="#" onClick={(event) => { event.preventDefault(); setPage("list"); }}>
          <span className="brand-mark small">勤</span>
          <span>勤怠連絡システム <small>遅刻</small></span>
        </a>
        <div className="account">
          <span className="avatar">{user.name.slice(0, 1)}</span>
          <span className="account-name">{user.name}<small>{roleLabels[user.roleKey] ?? user.roleKey}</small></span>
          <button className="text-button" onClick={() => void logout()}>ログアウト</button>
        </div>
      </header>
      <div className="layout">
        <nav className="sidebar" aria-label="メインメニュー">
          <p className="nav-caption">メニュー</p>
          <button className={page === "list" ? "nav-item selected" : "nav-item"} onClick={() => setPage("list")}>
            <span>▤</span> 勤怠連絡一覧
          </button>
          <button className={page === "register" ? "nav-item selected" : "nav-item"} onClick={() => setPage("register")}>
            <span>＋</span> 遅刻連絡を登録
          </button>
        </nav>
        <main className="content">
          <div className="page-heading">
            <div>
              <p className="eyebrow">ATTENDANCE NOTICE</p>
              <h1>{page === "list" ? "勤怠連絡一覧" : "遅刻連絡を登録"}</h1>
              <p className="muted">{page === "list" ? "参照権限の範囲内で連絡を検索できます。" : "遅刻に関する情報を入力してください。"}</p>
            </div>
            {page === "list" && <button className="button primary" onClick={() => setPage("register")}>＋ 新規登録</button>}
          </div>
          {error && <div className="alert" role="alert">{error}<button onClick={() => setError("")}>閉じる</button></div>}
          {page === "list" ? (
            <NoticeList
              notices={notices}
              filter={filter}
              setFilter={setFilter}
              onSearch={() => setAppliedFilter({ ...filter })}
              onClear={() => { setFilter({}); setAppliedFilter({}); }}
              onExport={() => void exportCsv()}
              loading={busy}
              roleKey={user.roleKey}
            />
          ) : (
            <NoticeForm onSubmit={(input) => void register(input)} onCancel={() => setPage("list")} busy={busy} user={user} />
          )}
          <footer>開発用デモ環境 · デモアカウントとデータは本番利用できません</footer>
        </main>
      </div>
    </div>
  );
}

function NoticeList({ notices, filter, setFilter, onSearch, onClear, onExport, loading, roleKey }: {
  notices: Notice[];
  filter: NoticeFilter;
  setFilter: (filter: NoticeFilter) => void;
  onSearch: () => void;
  onClear: () => void;
  onExport: () => void;
  loading: boolean;
  roleKey: string;
}) {
  const [detail, setDetail] = useState<Notice | null>(null);
  function update(key: keyof NoticeFilter, value: string) {
    setFilter({ ...filter, [key]: value });
  }
  return (
    <>
      <section className="stats">
        <article className="stat-card"><span>検索結果</span><strong>{notices.length}<small> 件</small></strong></article>
        <article className="stat-card"><span>遅刻理由「電車遅延」</span><strong>{notices.filter((notice) => notice.reasonCategory === "電車遅延").length}<small> 件</small></strong></article>
        <article className="stat-card"><span>参照範囲</span><strong className="scope">{roleLabels[roleKey] ?? "ログイン中ユーザー"}</strong></article>
      </section>
      <section className="panel">
        <div className="panel-title"><div><h2>検索条件</h2><p>日付を指定しない場合は過去分を含めて検索します。</p></div></div>
        <div className="filter-grid">
          <Field label="開始日"><input type="date" value={filter.from ?? ""} onChange={(event) => update("from", event.target.value)} /></Field>
          <Field label="終了日"><input type="date" value={filter.to ?? ""} onChange={(event) => update("to", event.target.value)} /></Field>
          <Field label="社員"><input value={filter.employee ?? ""} placeholder="氏名・社員番号" onChange={(event) => update("employee", event.target.value)} /></Field>
          <Field label="路線"><input value={filter.route ?? ""} placeholder="路線名" onChange={(event) => update("route", event.target.value)} /></Field>
          <Field label="遅刻理由"><select value={filter.reason ?? ""} onChange={(event) => update("reason", event.target.value)}>
            <option value="">すべて</option><option>電車遅延</option><option>事故</option><option>病院</option><option>その他</option>
          </select></Field>
        </div>
        <div className="panel-actions">
          <button className="button secondary" onClick={onClear}>条件クリア</button>
          <button className="button secondary" onClick={onExport}>CSV出力</button>
          <button className="button primary" onClick={onSearch}>検索</button>
        </div>
      </section>
      <section className="panel results">
        <div className="panel-title result-title"><div><h2>勤怠連絡</h2><p>{loading ? "検索中..." : `${notices.length} 件`}</p></div></div>
        <div className="table-scroll">
          <table>
            <thead><tr><th>遅刻日</th><th>社員</th><th>所属</th><th>理由</th><th>路線</th><th>予定</th><th>詳細</th></tr></thead>
            <tbody>
              {notices.map((notice) => (
                <tr key={notice.id}>
                  <td>{notice.lateDate}</td>
                  <td><strong>{notice.employeeName}</strong><small className="subtext">{notice.employeeNumber}</small></td>
                  <td>{notice.teamName || notice.departmentName}</td>
                  <td><span className="tag">{notice.reasonCategory}</span></td>
                  <td>{notice.routeName || "—"}</td>
                  <td>{notice.scheduledTime.slice(0, 5)}</td>
                  <td><button className="link-button" onClick={() => setDetail(notice)}>詳細</button></td>
                </tr>
              ))}
              {!notices.length && <tr><td className="empty" colSpan={7}>{loading ? "読み込み中..." : "勤怠連絡はありません"}</td></tr>}
            </tbody>
          </table>
        </div>
      </section>
      {detail && <NoticeDetail notice={detail} onClose={() => setDetail(null)} />}
    </>
  );
}

function NoticeForm({ onSubmit, onCancel, busy, user }: {
  onSubmit: (input: Parameters<typeof api.createNotice>[0]) => void;
  onCancel: () => void;
  busy: boolean;
  user: User;
}) {
  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    onSubmit({
      lateDate: String(form.get("lateDate")),
      scheduledTime: String(form.get("scheduledTime")),
      actualTime: String(form.get("actualTime") || "") || undefined,
      reasonCategory: String(form.get("reasonCategory")),
      reasonDetail: String(form.get("reasonDetail") || ""),
      routeName: String(form.get("routeName") || ""),
      remarks: String(form.get("remarks") || ""),
    });
  }
  return (
    <form className="panel form-panel" onSubmit={submit}>
      <div className="panel-title"><div><h2>連絡内容</h2><p>登録した連絡は権限範囲内の利用者から参照できます。</p></div></div>
      <div className="form-grid">
        <Field label="社員番号"><input value={user.employeeNumber} disabled /></Field>
        <Field label="社員氏名"><input value={user.name} disabled /></Field>
        <Field label="遅刻日" required><input name="lateDate" type="date" max={new Date().toISOString().slice(0, 10)} required /></Field>
        <Field label="出勤予定時刻" required><input name="scheduledTime" type="time" required /></Field>
        <Field label="実際の出勤時刻"><input name="actualTime" type="time" /></Field>
        <Field label="遅刻理由区分" required><select name="reasonCategory" defaultValue="" required>
          <option value="" disabled>選択してください</option><option>電車遅延</option><option>事故</option><option>病院</option><option>その他</option>
        </select></Field>
        <Field label="使用路線"><input name="routeName" maxLength={100} /></Field>
        <Field label="遅刻理由詳細" wide><textarea name="reasonDetail" rows={3} maxLength={500} /></Field>
        <Field label="備考" wide><textarea name="remarks" rows={3} maxLength={500} /></Field>
      </div>
      <div className="panel-actions">
        <button type="button" className="button secondary" onClick={onCancel}>キャンセル</button>
        <button className="button primary" disabled={busy}>{busy ? "登録中..." : "登録する"}</button>
      </div>
    </form>
  );
}

function NoticeDetail({ notice, onClose }: { notice: Notice; onClose: () => void }) {
  return (
    <div className="modal-backdrop" role="presentation" onClick={onClose}>
      <section className="modal" role="dialog" aria-modal="true" aria-labelledby="detail-title" onClick={(event) => event.stopPropagation()}>
        <div className="panel-title"><div><p className="eyebrow">NOTICE #{notice.id}</p><h2 id="detail-title">勤怠連絡詳細</h2></div>
          <button className="icon-button" aria-label="閉じる" onClick={onClose}>×</button></div>
        <dl className="detail-grid">
          <dt>遅刻日</dt><dd>{notice.lateDate}</dd>
          <dt>社員</dt><dd>{notice.employeeName} ({notice.employeeNumber})</dd>
          <dt>所属</dt><dd>{notice.departmentName} / {notice.teamName || "—"}</dd>
          <dt>予定時刻</dt><dd>{notice.scheduledTime.slice(0, 5)}</dd>
          <dt>実際の時刻</dt><dd>{notice.actualTime?.slice(0, 5) || "—"}</dd>
          <dt>理由</dt><dd>{notice.reasonCategory}</dd>
          <dt>理由詳細</dt><dd>{notice.reasonDetail || "—"}</dd>
          <dt>路線</dt><dd>{notice.routeName || "—"}</dd>
          <dt>備考</dt><dd>{notice.remarks || "—"}</dd>
        </dl>
        <div className="panel-actions"><button className="button primary" onClick={onClose}>閉じる</button></div>
      </section>
    </div>
  );
}

function Field({ label, required, wide, children }: {
  label: string;
  required?: boolean;
  wide?: boolean;
  children: React.ReactNode;
}) {
  return <label className={`field${wide ? " wide" : ""}`}>
    <span>{label}{required && <i aria-hidden="true"> *</i>}</span>
    {children}
  </label>;
}
