import numpy as np
from sklearn.neural_network import MLPRegressor
rng=np.random.default_rng(2026)
def data(n):
    x=rng.random((n,4)); e,c,r,f=x.T; r=2*r
    return x,np.column_stack([e*(1+c)-c,f+(1-f)*(e*(1+c+2*r)-c-r)])
x,y=data(24000); xt,yt=data(4000)
m=MLPRegressor(hidden_layer_sizes=(12,8),activation='tanh',max_iter=220,random_state=42,batch_size=256,learning_rate_init=.004,early_stopping=True,n_iter_no_change=20,tol=1e-6).fit(x,y)
p=m.predict(xt)
print('MAE',np.mean(abs(p-yt),axis=0))
print('Agreement',np.mean(np.argmax(np.column_stack([np.zeros(len(p)),p]),axis=1)==np.argmax(np.column_stack([np.zeros(len(p)),yt]),axis=1)))
for w,b in zip(m.coefs_,m.intercepts_):
    print('W',','.join(f'{v:.7f}' for v in w.flatten()))
    print('B',','.join(f'{v:.7f}' for v in b))
